package com.cerience.reader.app;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

/* JADX INFO: loaded from: classes.dex */
public class FileAdapter extends BaseAdapter {
    public static final int FILE_VIEW_ICONS = 1;
    public static final int FILE_VIEW_LIST = 2;
    private static final int INITIALIZED = -1;
    private Bitmap bmBox;
    private Bitmap bmDropbox;
    private Bitmap bmFolder;
    private Bitmap bmGoogleDrive;
    private Bitmap bmMicrosoftSkyDrive;
    private Bitmap bmPDF;
    private Bitmap bmUp;
    private Context context;
    private FileItem[] fileItems;
    private int layout;
    private int progressPos = -1;
    private ThumbnailManager thumbnailManager;

    public FileAdapter(Context contextA, ThumbnailManager thumbnailManagerA) {
        this.context = contextA.getApplicationContext();
        this.thumbnailManager = thumbnailManagerA;
        this.bmFolder = BitmapFactory.decodeResource(this.context.getResources(), C0180R.drawable.cer_ic_list_folder);
        this.bmPDF = BitmapFactory.decodeResource(this.context.getResources(), C0180R.drawable.cer_ic_list_pdf);
        this.bmUp = BitmapFactory.decodeResource(this.context.getResources(), C0180R.drawable.cer_ic_list_up);
    }

    @Override // android.widget.Adapter
    public int getCount() {
        if (this.fileItems != null) {
            return this.fileItems.length;
        }
        return 0;
    }

    @Override // android.widget.Adapter
    public FileItem getItem(int position) {
        return this.fileItems[position];
    }

    @Override // android.widget.Adapter
    public long getItemId(int position) {
        return position;
    }

    @Override // android.widget.BaseAdapter, android.widget.Adapter
    public int getViewTypeCount() {
        return 2;
    }

    @Override // android.widget.BaseAdapter, android.widget.Adapter
    public int getItemViewType(int position) {
        synchronized (this) {
            return this.layout == 1 ? 0 : 1;
        }
    }

    @Override // android.widget.Adapter
    public View getView(int position, View convertView, ViewGroup parent) {
        View listView;
        synchronized (this) {
            listView = this.layout == 2 ? getListView(position, convertView, parent) : getGridView(position, convertView, parent);
        }
        return listView;
    }

    public void setProgressPos(int position) {
        this.progressPos = position;
    }

    public void update(FileItem[] fileItemsA, int layoutA) {
        synchronized (this) {
            if (fileItemsA != null) {
                this.fileItems = fileItemsA;
                this.layout = layoutA;
                notifyDataSetChanged();
            } else {
                this.layout = layoutA;
                notifyDataSetChanged();
            }
            throw th;
        }
    }

    private Bitmap getBitmap(FileItem fileItem) {
        Bitmap bm;
        if (fileItem.isFile()) {
            if (this.thumbnailManager != null) {
                bm = this.thumbnailManager.getThumbnail(fileItem);
            } else {
                bm = null;
            }
            if (bm == null) {
                Bitmap bm2 = this.bmPDF;
                return bm2;
            }
            return bm;
        }
        if (fileItem.isUp()) {
            Bitmap bm3 = this.bmUp;
            return bm3;
        }
        if (fileItem.isAccount()) {
            int type = fileItem.getType();
            if (type == 6) {
                if (this.bmBox == null) {
                    this.bmBox = BitmapFactory.decodeResource(this.context.getResources(), C0180R.drawable.cer_ic_list_box);
                }
                Bitmap bm4 = this.bmBox;
                return bm4;
            }
            if (type == 4) {
                if (this.bmDropbox == null) {
                    this.bmDropbox = BitmapFactory.decodeResource(this.context.getResources(), C0180R.drawable.cer_ic_list_dropbox);
                }
                Bitmap bm5 = this.bmDropbox;
                return bm5;
            }
            if (type == 5) {
                if (this.bmGoogleDrive == null) {
                    this.bmGoogleDrive = BitmapFactory.decodeResource(this.context.getResources(), C0180R.drawable.cer_ic_list_google_drive);
                }
                Bitmap bm6 = this.bmGoogleDrive;
                return bm6;
            }
            if (type == 7) {
                if (this.bmMicrosoftSkyDrive == null) {
                    this.bmMicrosoftSkyDrive = BitmapFactory.decodeResource(this.context.getResources(), C0180R.drawable.cer_ic_list_microsoft_skydrive);
                }
                Bitmap bm7 = this.bmMicrosoftSkyDrive;
                return bm7;
            }
            return null;
        }
        Bitmap bm8 = this.bmFolder;
        return bm8;
    }

    private View getGridView(int position, View convertView, ViewGroup parent) {
        View view;
        if (convertView == null) {
            view = LayoutInflater.from(this.context).inflate(C0180R.layout.cer_file_item, parent, false);
        } else {
            view = convertView;
        }
        FileItem fileItem = getItem(position);
        Bitmap bitmap = getBitmap(fileItem);
        ImageView iconView = (ImageView) view.findViewById(C0180R.id.cer_icon);
        iconView.setImageBitmap(bitmap);
        TextView nameView = (TextView) view.findViewById(C0180R.id.cer_name);
        String name = fileItem.getName(this.context);
        if (fileItem.isAccount()) {
            nameView.setLines(5);
            String details = fileItem.getDetails(this.context);
            if (details.length() > 0) {
                name = String.valueOf(name) + " (" + details + ")";
            }
        } else {
            nameView.setLines(2);
        }
        nameView.setText(name);
        ProgressBar progressBar = (ProgressBar) view.findViewById(C0180R.id.cer_progress);
        if ((position == this.progressPos || this.progressPos == -1) && bitmap == null && fileItem.isFile() && fileItem.exists() && this.thumbnailManager != null) {
            this.progressPos = position;
            progressBar.setVisibility(0);
        } else {
            progressBar.setVisibility(4);
        }
        return view;
    }

    private View getListView(int position, View convertView, ViewGroup parent) {
        View view;
        if (convertView == null) {
            view = LayoutInflater.from(this.context).inflate(C0180R.layout.cer_file_row, parent, false);
        } else {
            view = convertView;
        }
        FileItem fileItem = getItem(position);
        Bitmap bitmap = getBitmap(fileItem);
        ImageView iconView = (ImageView) view.findViewById(C0180R.id.cer_icon);
        iconView.setImageBitmap(bitmap);
        TextView nameView = (TextView) view.findViewById(C0180R.id.cer_name);
        nameView.setText(fileItem.getName(this.context));
        TextView detailsView = (TextView) view.findViewById(C0180R.id.cer_details);
        String details = fileItem.getDetails(this.context);
        if (details.length() > 0) {
            detailsView.setText(details);
            detailsView.setVisibility(0);
        } else {
            detailsView.setVisibility(8);
        }
        ProgressBar progressBar = (ProgressBar) view.findViewById(C0180R.id.cer_progress);
        if ((position == this.progressPos || this.progressPos == -1) && bitmap == null && fileItem.isFile() && fileItem.exists() && this.thumbnailManager != null) {
            this.progressPos = position;
            progressBar.setVisibility(0);
        } else {
            progressBar.setVisibility(4);
        }
        iconView.setVisibility(0);
        nameView.setVisibility(0);
        nameView.setGravity(19);
        return view;
    }
}
