package com.cerience.reader.app;

import android.app.Activity;
import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.support.v4.view.MotionEventCompat;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.PopupWindow;
import android.widget.ProgressBar;
import android.widget.TextView;
import com.cerience.reader.cpdf.PdfAnnot;
import com.cerience.reader.cpdf.PdfAnnotList;
import java.util.Vector;
import org.apache.commons.lang.StringUtils;

/* JADX INFO: loaded from: classes.dex */
public class CommentsPopup extends ActionBarPopup {
    private boolean cancelled;
    private Vector<PdfAnnot> comments;
    private CommentsAdapter commentsAdapter;
    private ProgressBar footerProgress;
    private TextView footerSubtitle;
    private TextView footerTitle;
    private View footerView;
    private ListView listView;
    private int loadingPageNum;
    private Thread loadingThread;

    public CommentsPopup(Activity activityA, RenderView renderViewA) {
        super(activityA, renderViewA);
        this.comments = new Vector<>();
        View view = LayoutInflater.from(activityA).inflate(C0180R.layout.cer_comments, (ViewGroup) null);
        setContentView(view);
        this.listView = (ListView) view.findViewById(android.R.id.list);
        LayoutInflater inflater = LayoutInflater.from(activityA);
        this.footerView = inflater.inflate(C0180R.layout.cer_list_status, (ViewGroup) null);
        this.footerProgress = (ProgressBar) this.footerView.findViewById(C0180R.id.cer_status_progress);
        this.footerTitle = (TextView) this.footerView.findViewById(C0180R.id.cer_status_title);
        this.footerSubtitle = (TextView) this.footerView.findViewById(C0180R.id.cer_status_subtitle);
        this.listView.addFooterView(this.footerView, null, false);
        this.commentsAdapter = new CommentsAdapter();
        this.listView.setAdapter((ListAdapter) this.commentsAdapter);
        this.listView.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.cerience.reader.app.CommentsPopup.1
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> parent, View view2, int position, long id) {
                PdfAnnot ao = (PdfAnnot) CommentsPopup.this.comments.elementAt(position);
                CommentsPopup.this.renderView.gotoLocation(ao.getPageNum(), 10, ao.getUserPoint(), 1, false);
            }
        });
        setOnDismissListener(new PopupWindow.OnDismissListener() { // from class: com.cerience.reader.app.CommentsPopup.2
            @Override // android.widget.PopupWindow.OnDismissListener
            public void onDismiss() {
                CommentsPopup.this.stopLoading();
            }
        });
        clearComments();
    }

    private void clearComments() {
        stopLoading();
        this.comments.removeAllElements();
        this.commentsAdapter.notifyDataSetChanged();
        this.loadingPageNum = 1;
        updateProgress();
    }

    public void show() {
        setWidth(getIdealWidth());
        setHeight(getAvailableHeight());
        clearComments();
        if (this.loadingPageNum >= 1 && this.loadingPageNum <= this.totalPages) {
            startLoading();
        } else {
            updateProgress();
        }
        showAtLocation(this.renderView, 53, 0, getTopPosition());
    }

    private void startLoading() {
        this.loadingThread = new Thread() { // from class: com.cerience.reader.app.CommentsPopup.3
            @Override // java.lang.Thread, java.lang.Runnable
            public void run() {
                PdfAnnotList annotList = CommentsPopup.this.pdfRender.getAnnotList();
                for (int pageNum = CommentsPopup.this.loadingPageNum; pageNum <= CommentsPopup.this.totalPages && !CommentsPopup.this.cancelled; pageNum++) {
                    CommentsPopup.this.updateProgress();
                    final Vector<PdfAnnot> pageResults = annotList.getAnnotObjs(pageNum, true);
                    if (!CommentsPopup.this.cancelled) {
                        CommentsPopup.this.activity.runOnUiThread(new Runnable() { // from class: com.cerience.reader.app.CommentsPopup.3.1
                            @Override // java.lang.Runnable
                            public void run() {
                                if (pageResults.size() > 0) {
                                    for (PdfAnnot a : pageResults) {
                                        if (!a.isFormField()) {
                                            CommentsPopup.this.comments.add(a);
                                        }
                                    }
                                    CommentsPopup.this.commentsAdapter.notifyDataSetChanged();
                                }
                                CommentsPopup.this.loadingPageNum++;
                            }
                        });
                    }
                }
                CommentsPopup.this.loadingThread = null;
                CommentsPopup.this.updateProgress();
            }
        };
        this.loadingThread.start();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void stopLoading() {
        boolean z;
        if (this.loadingThread != null) {
            this.cancelled = true;
            try {
                this.loadingThread.join();
                z = false;
            } catch (InterruptedException e) {
                z = false;
            } catch (NullPointerException e2) {
                z = false;
            } finally {
                this.cancelled = false;
                this.loadingThread = null;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateProgress() {
        this.activity.runOnUiThread(new Runnable() { // from class: com.cerience.reader.app.CommentsPopup.4
            @Override // java.lang.Runnable
            public void run() {
                int progVis;
                String title;
                String subtitle;
                boolean loading = CommentsPopup.this.loadingThread != null;
                boolean completed = CommentsPopup.this.loadingThread == null && CommentsPopup.this.loadingPageNum > CommentsPopup.this.totalPages;
                Resources res = CommentsPopup.this.activity.getResources();
                if (loading) {
                    progVis = 0;
                    String title2 = Utils.replace(CommentsPopup.this.activity, C0180R.string.cer_misc_scanning, "%1", Integer.toString(CommentsPopup.this.loadingPageNum));
                    title = Utils.replace(title2, "%2", Integer.toString(CommentsPopup.this.totalPages));
                } else {
                    progVis = 8;
                    if (completed) {
                        title = res.getString(C0180R.string.cer_misc_scan_completed);
                    } else {
                        title = StringUtils.EMPTY;
                    }
                }
                if (loading || completed) {
                    int numResults = CommentsPopup.this.comments.size();
                    if (numResults == 0) {
                        subtitle = res.getString(C0180R.string.cer_misc_no_comments);
                    } else if (numResults == 1) {
                        subtitle = res.getString(C0180R.string.cer_misc_one_comment);
                    } else {
                        subtitle = Utils.replace(CommentsPopup.this.activity, C0180R.string.cer_misc_comments_found, "%1", Integer.toString(numResults));
                    }
                } else {
                    subtitle = StringUtils.EMPTY;
                }
                CommentsPopup.this.footerTitle.setText(title);
                CommentsPopup.this.footerSubtitle.setText(subtitle);
                CommentsPopup.this.footerProgress.setVisibility(progVis);
            }
        });
    }

    private class CommentsAdapter extends BaseAdapter {
        public CommentsAdapter() {
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return CommentsPopup.this.comments.size();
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
            View view;
            if (convertView == null) {
                view = LayoutInflater.from(CommentsPopup.this.activity).inflate(C0180R.layout.cer_comment_row, (ViewGroup) null);
            } else {
                view = convertView;
            }
            PdfAnnot comment = (PdfAnnot) CommentsPopup.this.comments.elementAt(position);
            TextView title = (TextView) view.findViewById(C0180R.id.cer_title);
            title.setText(Utils.replace(CommentsPopup.this.activity, C0180R.string.cer_misc_page_num, "%1", Integer.toString(comment.getPageNum())));
            TextView details = (TextView) view.findViewById(C0180R.id.cer_details);
            String contents = comment.getContents();
            if (contents.length() > 0) {
                details.setText(contents);
            } else {
                String subject = comment.getSubject();
                if (subject != null && subject.length() > 0) {
                    details.setText(subject);
                } else {
                    details.setText((CharSequence) null);
                }
            }
            ImageView imageView = (ImageView) view.findViewById(C0180R.id.cer_icon);
            CommentDrawable commentDrawable = CommentsPopup.this.new CommentDrawable(CommentsPopup.this.activity, comment.getType(), (-16777216) | comment.getForeColor().intValue());
            imageView.setImageDrawable(commentDrawable);
            return view;
        }
    }

    private class CommentDrawable extends Drawable {
        private int color;
        private int size;
        private int type;

        CommentDrawable(Context ctx, int type, int color) {
            this.color = color;
            this.type = type;
            this.size = Utils.calcScaledPixelSize(ctx, 36);
        }

        @Override // android.graphics.drawable.Drawable
        public void draw(Canvas canvas) {
            int resID;
            canvas.save();
            Paint paint = new Paint();
            paint.setAntiAlias(true);
            paint.setStrokeWidth(this.size / 11);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStyle(Paint.Style.FILL);
            Rect dst = new Rect(0, 0, this.size, this.size);
            Resources res = CommentsPopup.this.activity.getResources();
            if (this.type == 11 || this.type == 14 || this.type == 10 || this.type == 13 || this.type == 15 || this.type == 16 || this.type == 12 || this.type == 1) {
                if (this.type == 11) {
                    resID = C0180R.drawable.cer_ic_comment_arrow;
                } else if (this.type == 14) {
                    resID = C0180R.drawable.cer_ic_comment_cloud;
                } else if (this.type == 10) {
                    resID = C0180R.drawable.cer_ic_comment_line;
                } else if (this.type == 13) {
                    resID = C0180R.drawable.cer_ic_comment_oval;
                } else if (this.type == 15) {
                    resID = C0180R.drawable.cer_ic_comment_polygon;
                } else if (this.type == 16) {
                    resID = C0180R.drawable.cer_ic_comment_polygon_line;
                } else if (this.type == 12) {
                    resID = C0180R.drawable.cer_ic_comment_rectangle;
                } else if (this.type == 1) {
                    resID = C0180R.drawable.cer_ic_comment_sticky_note;
                } else {
                    resID = -1;
                }
                if (resID != -1) {
                    Bitmap bmOrig = BitmapFactory.decodeResource(res, resID);
                    Bitmap bmMutable = bmOrig.copy(Bitmap.Config.ARGB_8888, true);
                    Canvas c = new Canvas(bmMutable);
                    c.drawColor(this.color, PorterDuff.Mode.MULTIPLY);
                    canvas.drawBitmap(bmMutable, (Rect) null, dst, paint);
                    bmOrig.recycle();
                    bmMutable.recycle();
                }
            } else if (this.type == 4 || this.type == 2 || this.type == 5 || this.type == 6 || this.type == 3) {
                Bitmap bm = BitmapFactory.decodeResource(res, C0180R.drawable.cer_ic_comment_text_edit);
                canvas.drawBitmap(bm, (Rect) null, dst, paint);
                bm.recycle();
                paint.setColor(this.color);
                if (this.type == 4) {
                    canvas.drawLine((this.size * 2) / 11, this.size / 2, (this.size * 9) / 11, this.size / 2, paint);
                } else if (this.type == 2) {
                    paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.MULTIPLY));
                    canvas.drawRect(0.0f, this.size / 4, this.size, (this.size * 3) / 4, paint);
                } else if (this.type == 5) {
                    canvas.drawLine((this.size * 7) / 11, (this.size * 9) / 11, (this.size * 8) / 11, (this.size * 8) / 11, paint);
                    canvas.drawLine((this.size * 8) / 11, (this.size * 8) / 11, (this.size * 9) / 11, (this.size * 9) / 11, paint);
                } else if (this.type == 6) {
                    canvas.drawLine((this.size * 2) / 11, this.size / 2, (this.size * 9) / 11, this.size / 2, paint);
                    canvas.drawLine((this.size * 7) / 11, (this.size * 9) / 11, (this.size * 8) / 11, (this.size * 8) / 11, paint);
                    canvas.drawLine((this.size * 8) / 11, (this.size * 8) / 11, (this.size * 9) / 11, (this.size * 9) / 11, paint);
                } else {
                    canvas.drawLine((this.size * 2) / 11, (this.size * 9) / 11, (this.size * 9) / 11, (this.size * 9) / 11, paint);
                }
            } else if (this.type == 9) {
                Bitmap bm2 = BitmapFactory.decodeResource(res, C0180R.drawable.cer_ic_comment_callout);
                canvas.drawBitmap(bm2, (Rect) null, dst, paint);
                bm2.recycle();
            } else if (this.type == 18) {
                paint.setColor(this.color);
                canvas.drawLine((this.size * 2) / 11, (this.size * 10) / 11, (this.size * 9) / 11, (this.size * 10) / 11, paint);
                paint.setAlpha(MotionEventCompat.ACTION_MASK);
                Bitmap bm3 = BitmapFactory.decodeResource(res, C0180R.drawable.cer_ic_comment_pencil);
                canvas.drawBitmap(bm3, (Rect) null, dst, paint);
                bm3.recycle();
            } else if (this.type == 17) {
                Bitmap bm4 = BitmapFactory.decodeResource(res, C0180R.drawable.cer_ic_comment_stamp);
                canvas.drawBitmap(bm4, (Rect) null, dst, paint);
                bm4.recycle();
                paint.setColor(this.color);
                canvas.drawLine((this.size * 3) / 22, (this.size * 21) / 22, (this.size * 19) / 22, (this.size * 21) / 22, paint);
            } else if (this.type == 7) {
                Bitmap bm5 = BitmapFactory.decodeResource(res, C0180R.drawable.cer_ic_comment_text_box);
                canvas.drawBitmap(bm5, (Rect) null, dst, paint);
                bm5.recycle();
            } else if (this.type == 8) {
                Bitmap bm6 = BitmapFactory.decodeResource(res, C0180R.drawable.cer_ic_comment_typewriter);
                canvas.drawBitmap(bm6, (Rect) null, dst, paint);
                bm6.recycle();
            }
            canvas.restore();
        }

        @Override // android.graphics.drawable.Drawable
        public int getOpacity() {
            return -3;
        }

        @Override // android.graphics.drawable.Drawable
        public int getIntrinsicHeight() {
            return this.size;
        }

        @Override // android.graphics.drawable.Drawable
        public int getIntrinsicWidth() {
            return this.size;
        }

        @Override // android.graphics.drawable.Drawable
        public int getMinimumHeight() {
            return this.size;
        }

        @Override // android.graphics.drawable.Drawable
        public int getMinimumWidth() {
            return this.size;
        }

        @Override // android.graphics.drawable.Drawable
        public void setAlpha(int alpha) {
        }

        @Override // android.graphics.drawable.Drawable
        public void setColorFilter(ColorFilter cf) {
        }
    }
}
