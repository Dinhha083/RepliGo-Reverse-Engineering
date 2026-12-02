package com.cerience.reader.app;

import android.app.Activity;
import android.content.Context;
import android.os.Handler;
import android.os.Message;
import android.text.Editable;
import android.text.Spannable;
import android.text.TextWatcher;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.PopupWindow;
import android.widget.ProgressBar;
import android.widget.TextView;
import java.text.BreakIterator;
import java.util.Vector;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.commons.lang.StringUtils;

/* JADX INFO: loaded from: classes.dex */
public class SearchPopup extends ActionBarPopup implements Handler.Callback {
    private static final int MIN_KEYWORD_LENGTH = 3;
    private static final int MSG_SEARCH_CHANGED = 1;
    private boolean cancelled;
    private ImageButton clearBtn;
    private ProgressBar footerProgress;
    private TextView footerSubtitle;
    private TextView footerTitle;
    private View footerView;
    private Handler handler;
    private String keyword;
    private ListView listView;
    private SearchResultAdapter searchAdapter;
    private EditText searchEdit;
    private int searchPageNum;
    private Vector<SearchResult> searchResults;
    private Thread searchThread;

    public SearchPopup(Activity activityA, RenderView renderViewA) {
        super(activityA, renderViewA);
        this.keyword = StringUtils.EMPTY;
        this.searchResults = new Vector<>();
        this.handler = new Handler(this);
        LayoutInflater inflater = LayoutInflater.from(activityA);
        View view = inflater.inflate(C0180R.layout.cer_search, (ViewGroup) null);
        setContentView(view);
        setOnDismissListener(new PopupWindow.OnDismissListener() { // from class: com.cerience.reader.app.SearchPopup.1
            @Override // android.widget.PopupWindow.OnDismissListener
            public void onDismiss() {
                SearchPopup.this.stopSearching();
            }
        });
        this.listView = (ListView) view.findViewById(android.R.id.list);
        this.footerView = inflater.inflate(C0180R.layout.cer_list_status, (ViewGroup) null);
        this.footerProgress = (ProgressBar) this.footerView.findViewById(C0180R.id.cer_status_progress);
        this.footerTitle = (TextView) this.footerView.findViewById(C0180R.id.cer_status_title);
        this.footerSubtitle = (TextView) this.footerView.findViewById(C0180R.id.cer_status_subtitle);
        this.listView.addFooterView(this.footerView, null, false);
        this.searchAdapter = new SearchResultAdapter();
        this.listView.setAdapter((ListAdapter) this.searchAdapter);
        this.listView.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.cerience.reader.app.SearchPopup.2
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> parent, View view2, int position, long id) {
                SearchPopup.this.goToSearchResult((SearchResult) SearchPopup.this.searchResults.elementAt(position), SearchPopup.this.activity.getResources().getColor(C0180R.color.cer_search_highlight));
            }
        });
        this.listView.setOnTouchListener(new View.OnTouchListener() { // from class: com.cerience.reader.app.SearchPopup.3
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View v, MotionEvent event) {
                if (v.equals(SearchPopup.this.listView)) {
                    SearchPopup.this.showVirtualKeyboard(false);
                }
                return false;
            }
        });
        this.listView.setOnFocusChangeListener(new View.OnFocusChangeListener() { // from class: com.cerience.reader.app.SearchPopup.4
            @Override // android.view.View.OnFocusChangeListener
            public void onFocusChange(View v, boolean hasFocus) {
                if (!v.equals(SearchPopup.this.listView) || !hasFocus) {
                    return;
                }
                SearchPopup.this.showVirtualKeyboard(false);
            }
        });
        this.listView.setOnKeyListener(new View.OnKeyListener() { // from class: com.cerience.reader.app.SearchPopup.5
            @Override // android.view.View.OnKeyListener
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if (event.getAction() != 1 || keyCode != 84) {
                    return false;
                }
                SearchPopup.this.dismiss();
                return true;
            }
        });
        this.searchEdit = (EditText) view.findViewById(C0180R.id.cer_edit_search);
        this.searchEdit.addTextChangedListener(new TextWatcher() { // from class: com.cerience.reader.app.SearchPopup.6
            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable s) {
            }

            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                SearchPopup.this.handleTextChanged(true);
            }
        });
        this.searchEdit.setOnKeyListener(new View.OnKeyListener() { // from class: com.cerience.reader.app.SearchPopup.7
            @Override // android.view.View.OnKeyListener
            public boolean onKey(View v, int keyCode, KeyEvent event) {
                if (event.getAction() != 1 || keyCode != 84) {
                    return false;
                }
                SearchPopup.this.dismiss();
                return true;
            }
        });
        this.clearBtn = (ImageButton) view.findViewById(C0180R.id.cer_btn_clear);
        this.clearBtn.setEnabled(false);
        this.clearBtn.setOnClickListener(new View.OnClickListener() { // from class: com.cerience.reader.app.SearchPopup.8
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                SearchPopup.this.searchEdit.setText(StringUtils.EMPTY);
                SearchPopup.this.searchEdit.requestFocus();
                SearchPopup.this.showVirtualKeyboard(true);
                SearchPopup.this.handleTextChanged(false);
            }
        });
    }

    private void clearSearchResults() {
        stopSearching();
        this.searchResults.removeAllElements();
        this.searchAdapter.notifyDataSetChanged();
        this.searchPageNum = 1;
        updateProgress();
    }

    @Override // android.os.Handler.Callback
    public boolean handleMessage(Message msg) {
        if (msg.what == 1) {
            this.keyword = (String) msg.obj;
            if (this.keyword.length() >= 3) {
                startSearching();
            }
        }
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void handleTextChanged(boolean fromUser) {
        String text = this.searchEdit.getText().toString().trim();
        if (!text.equalsIgnoreCase(this.keyword)) {
            this.handler.removeMessages(1);
            clearSearchResults();
            Message msg = Message.obtain();
            msg.what = 1;
            msg.obj = text;
            this.handler.sendMessageDelayed(msg, fromUser ? 1000 : 0);
            this.clearBtn.setEnabled(text.length() > 0);
            if (this.renderView.getSearchRange() != null) {
                this.renderView.setSearchRange(null);
                this.renderView.postInvalidate();
            }
        }
    }

    public void show(String keywordA) {
        setWidth(getIdealWidth());
        setHeight(getAvailableHeight());
        if (keywordA != null && !keywordA.trim().equalsIgnoreCase(this.keyword)) {
            this.searchEdit.setText(keywordA);
            handleTextChanged(false);
            this.listView.requestFocus();
        } else if (this.searchPageNum >= 1 && this.searchPageNum <= this.totalPages && this.keyword.length() >= 3) {
            this.listView.requestFocus();
            startSearching();
        } else if (this.searchResults.size() == 0) {
            this.searchEdit.requestFocus();
            showVirtualKeyboard(true);
        } else {
            this.listView.requestFocus();
        }
        showAtLocation(this.renderView, 53, 0, getTopPosition());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showVirtualKeyboard(final boolean show) {
        this.searchEdit.postDelayed(new Runnable() { // from class: com.cerience.reader.app.SearchPopup.9
            @Override // java.lang.Runnable
            public void run() {
                InputMethodManager imm = (InputMethodManager) SearchPopup.this.activity.getSystemService("input_method");
                if (show) {
                    SearchPopup.this.searchEdit.requestFocus();
                    imm.showSoftInput(SearchPopup.this.searchEdit, 1);
                } else {
                    imm.hideSoftInputFromWindow(SearchPopup.this.searchEdit.getWindowToken(), 0);
                }
            }
        }, 100L);
    }

    private void startSearching() {
        this.searchThread = new Thread() { // from class: com.cerience.reader.app.SearchPopup.10
            @Override // java.lang.Thread, java.lang.Runnable
            public void run() {
                for (int pageNum = SearchPopup.this.searchPageNum; pageNum <= SearchPopup.this.totalPages && !SearchPopup.this.cancelled; pageNum++) {
                    SearchPopup.this.updateProgress();
                    final Vector<SearchResult> pageResults = SearchPopup.this.search(SearchPopup.this.keyword, pageNum);
                    if (!SearchPopup.this.cancelled) {
                        SearchPopup.this.activity.runOnUiThread(new Runnable() { // from class: com.cerience.reader.app.SearchPopup.10.1
                            @Override // java.lang.Runnable
                            public void run() {
                                if (pageResults.size() > 0) {
                                    SearchPopup.this.searchResults.addAll(pageResults);
                                    SearchPopup.this.searchAdapter.notifyDataSetChanged();
                                }
                                SearchPopup.this.searchPageNum++;
                            }
                        });
                    }
                }
                SearchPopup.this.searchThread = null;
                SearchPopup.this.updateProgress();
            }
        };
        this.searchThread.setPriority(1);
        this.searchThread.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void stopSearching() {
        if (this.searchThread != null) {
            this.cancelled = true;
            this.searchThread.interrupt();
            try {
                this.searchThread.join();
            } catch (InterruptedException e) {
            } catch (NullPointerException e2) {
            } finally {
                this.cancelled = false;
                this.searchThread = null;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateProgress() {
        this.activity.runOnUiThread(new Runnable() { // from class: com.cerience.reader.app.SearchPopup.11
            @Override // java.lang.Runnable
            public void run() {
                int progVis;
                String title;
                String subtitle;
                boolean searching = SearchPopup.this.searchThread != null;
                boolean completed = SearchPopup.this.searchThread == null && SearchPopup.this.searchPageNum > SearchPopup.this.totalPages;
                if (searching) {
                    progVis = 0;
                    String title2 = Utils.replace(SearchPopup.this.activity, C0180R.string.cer_misc_searching, "%1", Integer.toString(SearchPopup.this.searchPageNum));
                    title = Utils.replace(title2, "%2", Integer.toString(SearchPopup.this.totalPages));
                } else {
                    progVis = 8;
                    if (completed) {
                        title = SearchPopup.this.activity.getResources().getString(C0180R.string.cer_misc_search_completed);
                    } else {
                        title = StringUtils.EMPTY;
                    }
                }
                if (searching || completed) {
                    int numResults = SearchPopup.this.searchResults.size();
                    if (numResults == 0) {
                        subtitle = SearchPopup.this.activity.getResources().getString(C0180R.string.cer_misc_no_matches);
                    } else if (numResults == 1) {
                        subtitle = SearchPopup.this.activity.getResources().getString(C0180R.string.cer_misc_one_match);
                    } else {
                        subtitle = Utils.replace(SearchPopup.this.activity, C0180R.string.cer_misc_matches_found, "%1", Integer.toString(numResults));
                    }
                } else {
                    subtitle = StringUtils.EMPTY;
                }
                SearchPopup.this.footerTitle.setText(title);
                SearchPopup.this.footerSubtitle.setText(subtitle);
                SearchPopup.this.footerProgress.setVisibility(progVis);
            }
        });
    }

    public class SearchResult {
        private int index;
        private String keyword;
        private int offset;
        private int pageNum;
        private String text;

        private SearchResult(String keyword, int pageNum, int index, String text, int offset) {
            this.keyword = keyword;
            this.pageNum = pageNum;
            this.index = index;
            this.text = text;
            this.offset = offset;
        }

        /* synthetic */ SearchResult(SearchPopup searchPopup, String str, int i, int i2, String str2, int i3, SearchResult searchResult) {
            this(str, i, i2, str2, i3);
        }

        public String getKeyword() {
            return this.keyword;
        }

        public int getPageNum() {
            return this.pageNum;
        }

        public int getIndex() {
            return this.index;
        }

        public String getText() {
            return this.text;
        }

        public int getOffset() {
            return this.offset;
        }
    }

    private class SearchResultAdapter extends BaseAdapter {
        public SearchResultAdapter() {
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return SearchPopup.this.searchResults.size();
        }

        @Override // android.widget.Adapter
        public Object getItem(int position) {
            return Integer.valueOf(position);
        }

        @Override // android.widget.Adapter
        public long getItemId(int position) {
            return position;
        }

        @Override // android.widget.Adapter
        public View getView(int position, View convertView, ViewGroup parent) {
            SearchResult sr = (SearchResult) SearchPopup.this.searchResults.elementAt(position);
            String title = Utils.replace(SearchPopup.this.activity, C0180R.string.cer_misc_page_num, "%1", Integer.toString(sr.getPageNum()));
            String desc = sr.getText();
            int start = sr.getOffset();
            int end = start + Math.min(sr.getKeyword().length(), desc.length());
            if (convertView == null) {
                return SearchPopup.this.new SearchResultView(SearchPopup.this.activity, title, desc, start, end);
            }
            SearchResultView srv = (SearchResultView) convertView;
            srv.setTitle(title);
            srv.setDesc(desc, start, end);
            return srv;
        }
    }

    private class SearchResultView extends LinearLayout {
        private TextView descView;
        private TextView titleView;

        public SearchResultView(Context ctx, String title, String desc, int start, int end) {
            super(ctx);
            setOrientation(1);
            this.titleView = new TextView(ctx);
            setTitle(title);
            addView(this.titleView, new LinearLayout.LayoutParams(-1, -2));
            this.descView = new TextView(ctx);
            setDesc(desc, start, end);
            addView(this.descView, new LinearLayout.LayoutParams(-1, -2));
        }

        public void setTitle(String title) {
            this.titleView.setTextColor(SearchPopup.this.activity.getResources().getColor(C0180R.color.cer_list_colorful));
            this.titleView.setTypeface(this.titleView.getTypeface(), 1);
            this.titleView.setText(title);
        }

        public void setDesc(String desc, int start, int end) {
            this.descView.setText(desc, TextView.BufferType.SPANNABLE);
            this.descView.setTextColor(SearchPopup.this.activity.getResources().getColor(C0180R.color.cer_text_popup));
            Spannable sp = (Spannable) this.descView.getText();
            sp.setSpan(new StyleSpan(1), start, end, 33);
            sp.setSpan(new ForegroundColorSpan(SearchPopup.this.activity.getResources().getColor(C0180R.color.cer_list_highlight)), start, end, 33);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void goToSearchResult(SearchResult sr, int color) {
        this.renderView.setSearchColor(color);
        String findLocation = String.valueOf(Integer.toString(sr.getIndex())) + ":" + sr.getKeyword();
        this.renderView.gotoLocation(sr.getPageNum(), 2, findLocation, 0, false);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public Vector<SearchResult> search(String keyword, int pageNum) {
        String pageText;
        int start;
        int end;
        Vector<SearchResult> sr = new Vector<>();
        if (keyword != null && (pageText = this.pdfRender.loadPageText(pageNum)) != null) {
            BreakIterator sbi = BreakIterator.getSentenceInstance();
            sbi.setText(pageText);
            Pattern p = Pattern.compile(keyword, 18);
            Matcher m = p.matcher(pageText);
            int index = 0;
            while (m.find()) {
                if (keyword.length() >= 3) {
                    start = m.start() + 1;
                    end = m.end() - 1;
                } else {
                    start = m.start();
                    end = m.end();
                }
                int contextStart = sbi.preceding(start);
                if (contextStart == -1) {
                    contextStart = 0;
                }
                int contextEnd = sbi.following(end);
                if (contextEnd == -1) {
                    contextEnd = pageText.length();
                }
                int offset = m.start() - contextStart;
                boolean ellipseBefore = false;
                String temp = pageText.substring(contextStart, contextEnd);
                BreakIterator wbi = BreakIterator.getWordInstance();
                wbi.setText(temp);
                int i = 0;
                for (int j = wbi.preceding(offset); j != -1; j = wbi.previous()) {
                    i++;
                    if (i == 10) {
                        temp = temp.substring(j);
                        offset -= j;
                        ellipseBefore = true;
                        break;
                    }
                }
                boolean ellipseAfter = false;
                BreakIterator wbi2 = BreakIterator.getWordInstance();
                wbi2.setText(temp);
                int i2 = 0;
                for (int j2 = wbi2.following(offset); j2 != -1; j2 = wbi2.next()) {
                    i2++;
                    if (i2 == 10) {
                        temp = temp.substring(0, j2);
                        ellipseAfter = true;
                        break;
                    }
                }
                String text = temp.trim();
                int len = text.length();
                if (len < temp.length()) {
                    char ch = text.charAt(0);
                    for (int i3 = 0; ch != temp.charAt(i3); i3++) {
                        offset--;
                    }
                }
                if (ellipseBefore) {
                    text = "..." + text;
                    offset += 3;
                }
                if (ellipseAfter) {
                    text = String.valueOf(text) + "...";
                }
                sr.add(new SearchResult(this, keyword, pageNum, index, text, offset, null));
                index++;
            }
        }
        return sr;
    }
}
