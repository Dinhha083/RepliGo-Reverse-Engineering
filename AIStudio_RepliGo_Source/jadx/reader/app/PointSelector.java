package com.cerience.reader.app;

import android.graphics.Point;
import android.view.MotionEvent;

/* JADX INFO: loaded from: classes.dex */
public class PointSelector extends ObjectSelector {
    private Point point;

    PointSelector(RenderView rv, Point point, ObjectSelector.OnSelectedListener listener) {
        super(rv, listener);
        this.point = point;
    }

    @Override // com.cerience.reader.app.ObjectSelector
    public int type() {
        return 1;
    }

    Point getPoint() {
        return this.point;
    }

    @Override // com.cerience.reader.app.ObjectSelector
    public boolean isEmpty() {
        return this.point == null;
    }

    @Override // com.cerience.reader.app.ObjectSelector
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == 0) {
            if (this.point == null) {
                this.point = this.f15rv.getPagePoint(this.f15rv.getRenderState().pageNum, event);
                this.state = 3;
            } else {
                this.state = 4;
            }
        } else if (event.getAction() == 1) {
            if (this.listener != null) {
                this.listener.onSelected(this);
            }
        } else if (event.getAction() == 3) {
            this.state = 4;
        }
        return (this.state & 2) != 0;
    }
}
