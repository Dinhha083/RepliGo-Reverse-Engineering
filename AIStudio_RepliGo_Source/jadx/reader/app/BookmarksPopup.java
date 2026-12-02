package com.cerience.reader.app;

import android.app.Activity;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import com.cerience.reader.pdf.LinkAction;
import com.cerience.reader.pdf.LinkGoTo;
import com.cerience.reader.pdf.LinkURI;
import com.cerience.reader.pdf.LinkUnknown;
import com.cerience.reader.pdf.OutlineItem;
import com.cerience.reader.render.XYPoint;
import java.util.Enumeration;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public class BookmarksPopup extends ActionBarPopup {
    private int indent;
    private ListView listView;

    public BookmarksPopup(Activity activityA, RenderView renderViewA) {
        super(activityA, renderViewA);
        View view = LayoutInflater.from(activityA).inflate(C0180R.layout.cer_bookmarks, (ViewGroup) null);
        setContentView(view);
        this.listView = (ListView) view.findViewById(android.R.id.list);
        BookmarksAdapter ba = new BookmarksAdapter(activityA);
        this.listView.setAdapter((ListAdapter) ba);
        expand(null);
        this.listView.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.cerience.reader.app.BookmarksPopup.1
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> parent, View view2, int position, long id) {
                BookmarksAdapter ba2 = (BookmarksAdapter) BookmarksPopup.this.listView.getAdapter();
                BookmarkItem bi = ba2.getItem(position);
                if (position == 0 || bi.outline != null) {
                    if (bi.expanded) {
                        BookmarksPopup.this.collapse(bi);
                        return;
                    } else {
                        BookmarksPopup.this.expand(bi);
                        return;
                    }
                }
                if (bi.f7oi == null && bi.pageNum == 0) {
                    if (position == 1) {
                        Utils.showAlertDlg(ba2.getContext(), C0180R.string.cer_misc_how_to_add_personal_bookmarks, false);
                        return;
                    } else {
                        Utils.showAlertDlg(ba2.getContext(), C0180R.string.cer_misc_no_document_bookmarks, false);
                        return;
                    }
                }
                BookmarksPopup.this.goTo(bi);
            }
        });
        this.indent = Utils.calcScaledPixelSize(this.activity, 16);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void collapse(BookmarkItem bi) {
        BookmarksAdapter ba = (BookmarksAdapter) this.listView.getAdapter();
        int position = ba.getPosition(bi) + 1;
        while (position < ba.getCount()) {
            BookmarkItem bi2 = ba.getItem(position);
            if (bi2.level <= bi.level) {
                break;
            } else {
                ba.remove(bi2);
            }
        }
        bi.expanded = false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void expand(BookmarkItem bi) {
        BookmarksAdapter ba = (BookmarksAdapter) this.listView.getAdapter();
        RenderState rs = this.renderView.getRenderState();
        if (bi == null) {
            BookmarkItem bi1 = new BookmarkItem(ba.getContext().getString(C0180R.string.cer_misc_personal_bookmarks), 0, 0);
            ba.add(bi1);
            Vector<OutlineItem> outline = this.pdfRender.getOutline();
            if (outline == null) {
                outline = new Vector<>();
            }
            BookmarkItem bi2 = new BookmarkItem(ba.getContext().getString(C0180R.string.cer_misc_document_bookmarks), outline, 0);
            ba.add(bi2);
            if (rs.bookmarkInfo != null && rs.bookmarkInfo.pageNums.size() > 0) {
                expand(bi1);
            }
            if (outline.size() > 0) {
                expand(bi2);
                return;
            }
            return;
        }
        int level = bi.level + 1;
        int position = ba.getPosition(bi);
        if (bi.outline != null) {
            if (bi.outline.size() > 0) {
                Enumeration<OutlineItem> en = bi.outline.elements();
                while (en.hasMoreElements()) {
                    OutlineItem oi = en.nextElement();
                    position++;
                    ba.insert(new BookmarkItem(oi, level), position);
                }
            } else {
                ba.insert(new BookmarkItem(ba.getContext().getString(C0180R.string.cer_no_bookmarks), 0, level), position + 1);
            }
        } else if (bi.name != null) {
            if (rs.bookmarkInfo != null && rs.bookmarkInfo.pageNums.size() > 0) {
                for (int i = 0; i < rs.bookmarkInfo.pageNums.size(); i++) {
                    position++;
                    ba.insert(new BookmarkItem(rs.bookmarkInfo.names.elementAt(i), rs.bookmarkInfo.pageNums.elementAt(i).intValue(), 1), position);
                }
            } else {
                ba.insert(new BookmarkItem(ba.getContext().getString(C0180R.string.cer_no_bookmarks), 0, level), position + 1);
            }
        } else {
            bi.f7oi.open();
            Enumeration<OutlineItem> en2 = bi.f7oi.getKids().elements();
            while (en2.hasMoreElements()) {
                OutlineItem oi2 = en2.nextElement();
                position++;
                ba.insert(new BookmarkItem(oi2, level), position);
            }
            bi.f7oi.close();
        }
        bi.expanded = true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void goTo(BookmarkItem bi) {
        int pageNum;
        int position;
        if (bi == null && (position = this.listView.getSelectedItemPosition()) != -1) {
            BookmarksAdapter ba = (BookmarksAdapter) this.listView.getAdapter();
            bi = ba.getItem(position);
        }
        if (bi != null) {
            if (bi.name != null) {
                this.renderView.gotoPage(bi.pageNum, null, true, true);
                return;
            }
            LinkAction li = bi.f7oi.getAction();
            if (li != null) {
                if (li.getKind() == 4) {
                    String uri = Utils.verifyURIScheme(((LinkURI) li).getURI());
                    if (uri != null) {
                        this.renderView.gotoURI(uri);
                        return;
                    }
                    return;
                }
                if (li.getKind() == 1) {
                    LinkTarget target = new LinkTarget((LinkGoTo) li, this.pdfRender);
                    if (target.isValid() && (pageNum = target.getPageNum()) > 0) {
                        this.renderView.gotoLocation(pageNum, 10, new XYPoint(target.getXScroll(), target.getYScroll()), 0, false);
                        return;
                    }
                    return;
                }
                if (li.getKind() == 7 && ((LinkUnknown) li).getAction().equals("JavaScript")) {
                    Utils.showAlertDlg((Context) this.activity, C0180R.string.cer_javascript_unsupported, false);
                }
            }
        }
    }

    public void show() {
        BookmarksAdapter ba = (BookmarksAdapter) this.listView.getAdapter();
        BookmarkItem bi = ba.getItem(0);
        if (bi.expanded) {
            collapse(bi);
            expand(bi);
        }
        setWidth(getIdealWidth());
        setHeight(getAvailableHeight());
        showAtLocation(this.renderView, 53, 0, getTopPosition());
    }

    public class BookmarksAdapter extends ArrayAdapter<BookmarkItem> {
        private Context ctx;

        public BookmarksAdapter(Context context) {
            super(context, C0180R.layout.cer_bookmark_row);
            this.ctx = context;
        }

        @Override // android.widget.ArrayAdapter, android.widget.Adapter
        public View getView(int position, View convertView, ViewGroup parent) {
            View view;
            if (convertView == null) {
                view = LayoutInflater.from(this.ctx).inflate(C0180R.layout.cer_bookmark_row, (ViewGroup) null);
            } else {
                view = convertView;
            }
            final BookmarkItem bi = getItem(position);
            ImageView icon = (ImageView) view.findViewById(C0180R.id.cer_icon);
            if (bi.expanded) {
                icon.setImageResource(C0180R.drawable.cer_ic_list_collapse);
                icon.setVisibility(0);
            } else {
                icon.setImageResource(C0180R.drawable.cer_ic_list_expand);
                if (bi.outline != null) {
                    icon.setVisibility(0);
                } else if (bi.name != null) {
                    icon.setVisibility(bi.level == 0 ? 0 : 4);
                } else {
                    icon.setVisibility(bi.f7oi.hasKids() ? 0 : 4);
                }
            }
            icon.setPadding(bi.level * BookmarksPopup.this.indent, 0, 0, 0);
            icon.setOnClickListener(new View.OnClickListener() { // from class: com.cerience.reader.app.BookmarksPopup.BookmarksAdapter.1
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    if (!bi.expanded) {
                        if (bi.name != null) {
                            BookmarksPopup.this.expand(bi);
                            return;
                        } else {
                            if (bi.f7oi.hasKids()) {
                                BookmarksPopup.this.expand(bi);
                                return;
                            }
                            return;
                        }
                    }
                    if (bi.expanded) {
                        BookmarksPopup.this.collapse(bi);
                    }
                }
            });
            TextView name = (TextView) view.findViewById(C0180R.id.cer_name);
            name.setTypeface(null, 0);
            if (bi.name != null) {
                name.setText(bi.name);
                if (bi.level > 0 && bi.pageNum == 0) {
                    name.setTypeface(null, 2);
                }
            } else if (bi.f7oi != null) {
                name.setText(bi.f7oi.getTitle());
            }
            return view;
        }
    }

    private class BookmarkItem {
        public boolean expanded;
        public int level;
        public String name;

        /* JADX INFO: renamed from: oi */
        public OutlineItem f7oi;
        Vector<OutlineItem> outline;
        public int pageNum;

        public BookmarkItem(String name, int pageNum, int level) {
            this.name = name;
            this.pageNum = pageNum;
            this.level = level;
        }

        public BookmarkItem(String name, Vector<OutlineItem> outline, int level) {
            this.name = name;
            this.outline = outline;
            this.level = level;
        }

        public BookmarkItem(OutlineItem oi, int level) {
            this.f7oi = oi;
            this.level = level;
        }
    }
}
