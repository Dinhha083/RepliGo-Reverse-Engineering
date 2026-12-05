package com.cerience.reader.app;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Point;
import android.graphics.PointF;
import android.graphics.Rect;
import android.graphics.RectF;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.ViewConfiguration;
import com.cerience.reader.cpdf.PdfAnnot;
import com.cerience.reader.cpdf.PdfAnnotList;
import com.cerience.reader.cpdf.PdfField;
import com.cerience.reader.cpdf.PdfUtils;
import com.cerience.reader.cpdf.PdfWidgetAnnot;
import com.cerience.reader.cpdf.TextRenderer;
import com.cerience.reader.pdf.Page;
import com.cerience.reader.render.XYRect;
import java.util.Iterator;
import java.util.Vector;
import org.apache.commons.lang.StringUtils;

/* JADX INFO: loaded from: classes.dex */
public class FormTool extends ObjectSelector implements TextEditor.TextEditorCallback {
    private static FormTool instance;
    private boolean activateOnDown;
    private PdfAnnotList annotList;
    private Page curPage;
    private TextEditor editor;
    private PdfWidgetAnnot eventWidget;
    private FieldHandler fieldHandler;
    private boolean moveEvent;
    private int pageNum;
    protected PointF prevScreenPt;
    private Vector<PdfWidgetAnnot> widgetList;

    static ObjectSelector getInstance(RenderView rv, PdfAnnot annot, boolean activateOnDown) {
        if (instance == null) {
            instance = new FormTool(rv, annot);
            instance.activateOnDown = activateOnDown;
        } else {
            instance.setWidget((PdfWidgetAnnot) annot);
        }
        return instance;
    }

    FormTool(RenderView rv, PdfAnnot annot) {
        super(rv);
        this.pageNum = annot.getPageNum();
        RenderState rs = rv.getRenderState();
        this.curPage = rs.pdfRender.getPage(this.pageNum);
        this.annotList = rs.pdfRender.getAnnotList();
        this.prevScreenPt = new PointF();
        buildWidgetList();
        this.editor = new TextEditor(rv, (PdfWidgetAnnot) annot, this);
        this.fieldHandler = FieldHandler.createInstance(rv, this, (PdfWidgetAnnot) annot, this.editor);
    }

    @Override // com.cerience.reader.app.ObjectSelector
    public int type() {
        return 5;
    }

    @Override // com.cerience.reader.app.ObjectSelector
    public int getSoftKeyboardSize() {
        return this.editor.getSoftKeyboardSize();
    }

    @Override // com.cerience.reader.app.ObjectSelector
    public boolean isEmpty() {
        return false;
    }

    @Override // com.cerience.reader.app.ObjectSelector
    public boolean isEditing() {
        return this.editor.isEditing();
    }

    @Override // com.cerience.reader.app.ObjectSelector
    public boolean allowLongPressEvents() {
        return false;
    }

    @Override // com.cerience.reader.app.ObjectSelector
    public void cancel(boolean repaint) {
        this.fieldHandler.cancel();
        if (this.editor != null) {
            this.editor.deactivate();
        }
        instance = null;
        super.cancel(repaint);
    }

    void setWidget(PdfWidgetAnnot widget) {
        if (widget != null) {
            if (this.fieldHandler == null || this.fieldHandler.getActiveWidget() != widget) {
                this.fieldHandler = FieldHandler.createInstance(this.f15rv, this, widget, this.editor);
            }
            this.fieldHandler.setHasFocus(true);
        }
        this.editor.setWidget(widget);
        this.f15rv.invalidate();
    }

    @Override // com.cerience.reader.app.ObjectSelector
    public void setText(String text) {
        this.editor.setText(text);
    }

    @Override // com.cerience.reader.app.ObjectSelector
    protected void onConfigurationChanged(Configuration newConfig) {
        this.fieldHandler.onConfigurationChanged(newConfig);
    }

    @Override // com.cerience.reader.app.ObjectSelector
    public boolean onTouchEvent(MotionEvent event) {
        boolean handled = false;
        if (event.getAction() == 0) {
            this.prevScreenPt.x = event.getRawX();
            this.prevScreenPt.y = event.getRawY();
            Point pagePt = this.f15rv.getPagePoint(this.pageNum, event);
            this.eventWidget = findActiveWidget(pagePt);
            if (this.eventWidget != null && this.activateOnDown) {
                this.fieldHandler = FieldHandler.createInstance(this.f15rv, this, this.eventWidget, this.editor);
                this.editor.setWidget(this.eventWidget);
                handled = this.fieldHandler.onTouchUp(pagePt, event);
            } else if (isPinchZoomEvent(event)) {
                this.moveEvent = true;
            }
            this.state = handled ? 3 : 1;
        } else if (event.getAction() == 2) {
            this.moveEvent |= isMoveEvent(event);
        } else if (event.getAction() == 1) {
            if (!this.moveEvent) {
                if (this.eventWidget != null) {
                    if (this.eventWidget != this.fieldHandler.getActiveWidget()) {
                        this.fieldHandler = FieldHandler.createInstance(this.f15rv, this, this.eventWidget, this.editor);
                        this.editor.setWidget(this.eventWidget);
                    }
                    this.fieldHandler.onTouchUp(this.f15rv.getPagePoint(this.pageNum, event), event);
                    handled = true;
                } else {
                    this.editor.setWidget(null);
                }
                this.state = handled ? 3 : 1;
            }
            this.moveEvent = false;
        } else if (event.getAction() == 3) {
            if (this.fieldHandler != null) {
                handled = this.fieldHandler.onTouchCancel();
            }
            this.moveEvent = false;
        }
        this.activateOnDown = false;
        return handled;
    }

    @Override // com.cerience.reader.app.ObjectSelector
    public void draw(Canvas canvas) {
        if (this.state != 4 && !this.f15rv.getRenderState().readMode) {
            this.fieldHandler.draw(canvas);
        }
    }

    private void buildWidgetList() {
        this.widgetList = new Vector<>();
        Vector<PdfAnnot> annots = this.annotList.getAnnotObjs(this.pageNum, true);
        for (PdfAnnot a : annots) {
            if (a.getType() == 21) {
                this.widgetList.addElement((PdfWidgetAnnot) a);
            }
        }
    }

    private PdfWidgetAnnot findActiveWidget(Point devPt) {
        for (PdfWidgetAnnot widget : this.widgetList) {
            if (widget.isSupported() && FieldHandler.contains(widget.getDevRect(), devPt.x, devPt.y)) {
                return widget;
            }
        }
        return null;
    }

    protected boolean isMoveEvent(MotionEvent event) {
        if (this.moveEvent) {
            return true;
        }
        int dx = (int) (this.prevScreenPt.x - event.getRawX());
        int dy = (int) (this.prevScreenPt.y - event.getRawY());
        this.prevScreenPt.x = event.getRawX();
        this.prevScreenPt.y = event.getRawY();
        int minMoveDist = ViewConfiguration.get(this.f15rv.getContext()).getScaledTouchSlop();
        return Math.abs(dx) > minMoveDist || Math.abs(dy) > minMoveDist;
    }

    Iterable<PdfWidgetAnnot> tabOrderWidgets() {
        return new WidgetTabOrder(this.curPage, this.annotList, null);
    }

    PdfWidgetAnnot nextTabWidget(PdfWidgetAnnot widget) {
        Iterator<PdfWidgetAnnot> witer = new WidgetTabOrder(this.curPage, this.annotList, widget);
        if (witer == null || !witer.hasNext()) {
            return null;
        }
        return witer.next();
    }

    public PdfWidgetAnnot getPrevTabWidget(PdfWidgetAnnot widget) {
        PdfWidgetAnnot prevWidget = null;
        for (PdfWidgetAnnot w : tabOrderWidgets()) {
            if (w == widget) {
                return prevWidget;
            }
            prevWidget = w;
        }
        return null;
    }

    @Override // com.cerience.reader.app.TextEditor.TextEditorCallback
    public boolean handleKeyPress(int keyCode, KeyEvent event) {
        int metaState = event.getMetaState();
        boolean isShiftPressed = (!event.isShiftPressed() && (metaState & 64) == 0 && (metaState & 128) == 0) ? false : true;
        PdfWidgetAnnot widget = this.fieldHandler.getActiveWidget();
        boolean isTabPress = false;
        if (keyCode == 61 || event.getUnicodeChar() == 9) {
            isTabPress = true;
        } else if (keyCode == 66 && widget.getField().flagIsClear(4096)) {
            isTabPress = true;
        }
        if ((isShiftPressed && isTabPress) || keyCode == 19) {
            if (!navigateTab(false)) {
                this.f15rv.cancelSelection(true);
            }
            return true;
        }
        if (!isTabPress && keyCode != 20) {
            return false;
        }
        if (!navigateTab(true)) {
            this.f15rv.cancelSelection(true);
        }
        return true;
    }

    @Override // com.cerience.reader.app.TextEditor.TextEditorCallback
    public boolean handleEditorEvent(int actionCode) {
        if (actionCode == 5) {
            return navigateTab(true);
        }
        if (actionCode == 6) {
            this.f15rv.cancelSelection(true);
        }
        return false;
    }

    @Override // com.cerience.reader.app.TextEditor.TextEditorCallback
    public boolean hasNextTab() {
        if (this.fieldHandler == null) {
            return false;
        }
        PdfWidgetAnnot widget = this.fieldHandler.getActiveWidget();
        return nextTabWidget(widget) != null;
    }

    @Override // com.cerience.reader.app.TextEditor.TextEditorCallback
    public boolean textChanged(CharSequence text, int start, int before) {
        String curText;
        PdfWidgetAnnot widget = this.fieldHandler.getActiveWidget();
        PdfField field = widget.getField();
        if (field.getType() == 2) {
            String newText = text.toString();
            PdfField.FieldValue fv = field.getValue();
            if (fv != null && (curText = fv.getString()) != null) {
                StringBuffer sb = new StringBuffer(curText);
                sb.replace(start, start + before, newText);
                newText = sb.toString();
                if (widget.isAutoFontSizing() && newText.length() < curText.length()) {
                    TextRenderer renderer = (TextRenderer) this.fieldHandler.getActiveWidget().getRenderer();
                    renderer.recalcFontSize();
                }
            }
            field.setStringValue(newText);
            for (PdfWidgetAnnot w : this.fieldHandler.getFieldWidgets()) {
                w.createRenderObjs();
                w.setDirty(true);
            }
            return true;
        }
        if (field.getType() == 1) {
            if (text.equals(" ")) {
                ((ButtonHandler) this.fieldHandler).toggleButton();
            }
        } else if (field.getType() == 3 && text.equals(" ")) {
            ((ChoiceHandler) this.fieldHandler).showPicker();
        }
        return false;
    }

    @Override // com.cerience.reader.app.TextEditor.TextEditorCallback
    public XYRect getCharRect(int textPos) {
        TextRenderer renderer = (TextRenderer) this.fieldHandler.getActiveWidget().getRenderer();
        return renderer.getCharObjRect(textPos);
    }

    @Override // com.cerience.reader.app.TextEditor.TextEditorCallback
    public int getCharObjPos(int x, int y) {
        if (!(this.fieldHandler instanceof TextHandler)) {
            return -1;
        }
        TextRenderer renderer = (TextRenderer) this.fieldHandler.getActiveWidget().getRenderer();
        return renderer.getCharObjPos(x, y);
    }

    @Override // com.cerience.reader.app.TextEditor.TextEditorCallback
    public int getFontHeight() {
        TextRenderer renderer = (TextRenderer) this.fieldHandler.getActiveWidget().getRenderer();
        return renderer.getFontHeight();
    }

    private boolean navigateTab(boolean forward) {
        PdfWidgetAnnot tabWidget;
        PdfWidgetAnnot widget = this.fieldHandler.getActiveWidget();
        if (forward) {
            tabWidget = nextTabWidget(widget);
        } else {
            tabWidget = getPrevTabWidget(widget);
        }
        setWidget(tabWidget);
        if (tabWidget == null) {
            return false;
        }
        int pos = getCharObjPos(Integer.MAX_VALUE, Integer.MAX_VALUE);
        this.editor.setTextPos(pos);
        this.editor.scrollToField(false, true);
        return true;
    }

    private static class FieldHandler {
        private static final int OUTLINE_COLOR = -26368;
        private static final int OUTLINE_DEV_PAD = 10;
        protected PdfWidgetAnnot activeWidget;
        protected XYRect devRect;
        protected PdfField field;
        protected Vector<PdfWidgetAnnot> fieldWidgets;
        protected boolean hasFocus;
        protected boolean moved;

        /* JADX INFO: renamed from: rv */
        protected RenderView f10rv;
        protected boolean zooming;

        static FieldHandler createInstance(RenderView rv, FormTool tool, PdfWidgetAnnot widget, TextEditor editor) {
            PdfField field = widget.getField();
            if (field.getType() == 3) {
                tool.getClass();
                FieldHandler handler = tool.new ChoiceHandler(rv, widget);
                return handler;
            }
            if (field.getType() == 1) {
                tool.getClass();
                FieldHandler handler2 = tool.new ButtonHandler(rv, widget);
                return handler2;
            }
            if (field.getType() == 2) {
                tool.getClass();
                FieldHandler handler3 = tool.new TextHandler(rv, widget, editor);
                return handler3;
            }
            FieldHandler handler4 = new FieldHandler(rv, widget);
            return handler4;
        }

        FieldHandler(RenderView rv, PdfWidgetAnnot widget) {
            this.f10rv = rv;
            setActiveWidget(widget);
            addWidgets();
            this.hasFocus = !this.field.isReadOnly();
        }

        protected void cancel() {
        }

        protected void setHasFocus(boolean hasFocus) {
            this.hasFocus = hasFocus;
        }

        protected boolean onTouchUp(Point devPt, MotionEvent event) {
            this.hasFocus = (this.moved || this.zooming) | this.hasFocus;
            this.zooming = false;
            this.moved = false;
            return !this.field.isReadOnly() && this.hasFocus;
        }

        protected boolean onTouchCancel() {
            this.hasFocus = (this.moved || this.zooming) | this.hasFocus;
            this.zooming = false;
            this.moved = false;
            return !this.field.isReadOnly() && this.hasFocus;
        }

        protected void onConfigurationChanged(Configuration newConfig) {
        }

        protected static boolean contains(XYRect devR, int x, int y) {
            return x > devR.f166x + (-10) && x < ((devR.f166x + devR.width) + (-1)) + 10 && y > devR.f167y + (-10) && y < ((devR.f167y + devR.height) + (-1)) + 10;
        }

        protected void setActiveWidget(PdfWidgetAnnot widget) {
            this.hasFocus = widget != null;
            if (this.hasFocus) {
                this.activeWidget = widget;
                this.field = widget.getField();
                this.devRect = widget.getDevRect();
            }
        }

        protected PdfWidgetAnnot getActiveWidget() {
            return this.activeWidget;
        }

        protected void addWidgets() {
            this.fieldWidgets = new Vector<>();
            for (PdfField.FieldOrWidget kid : this.field.kids()) {
                if (kid.isWidget()) {
                    this.fieldWidgets.addElement(kid.getWidget());
                }
            }
        }

        protected Vector<PdfWidgetAnnot> getFieldWidgets() {
            return this.fieldWidgets;
        }

        protected void draw(Canvas canvas) {
            if (this.activeWidget != null) {
                XYRect devR = new XYRect(this.devRect);
                devR.f166x -= 10;
                devR.f167y -= 10;
                devR.width += 20;
                devR.height += 20;
                Rect screenRect = this.f10rv.getScreenRect(this.activeWidget.getPageNum(), devR);
                float scale = this.f10rv.getRenderState().f22rc.hDevDPI / this.f10rv.getRenderState().f22rc.hUserDPI;
                Paint p = new Paint();
                p.setStyle(Paint.Style.STROKE);
                p.setAntiAlias(true);
                p.setColor(OUTLINE_COLOR);
                float strokeWidth = 10.0f * scale;
                p.setStrokeWidth(strokeWidth);
                float radius = 10.0f * scale;
                canvas.drawRoundRect(new RectF(screenRect), radius, radius, p);
            }
        }
    }

    private class ButtonHandler extends FieldHandler {
        ButtonHandler(RenderView rv, PdfWidgetAnnot widget) {
            super(rv, widget);
        }

        @Override // com.cerience.reader.app.FormTool.FieldHandler
        protected boolean onTouchUp(Point devPt, MotionEvent event) {
            boolean handled = super.onTouchUp(devPt, event);
            if (handled && this.hasFocus) {
                toggleButton();
            }
            return handled;
        }

        @Override // com.cerience.reader.app.FormTool.FieldHandler
        protected void draw(Canvas canvas) {
            if (this.field.flagIsClear(65536)) {
                super.draw(canvas);
            }
        }

        protected void setFieldValue() {
            PdfField.FieldValue fv = this.field.getValue();
            boolean allowToggleOff = this.fieldWidgets.size() == 1;
            if (allowToggleOff && fv != null && fv.isName() && !fv.getName().equals((Object) "Off") && !fv.getName().equals((Object) StringUtils.EMPTY)) {
                this.field.setNameValue("Off");
            } else {
                this.field.setNameValue(this.activeWidget.getAppearanceText());
            }
        }

        protected void toggleButton() {
            setFieldValue();
            for (PdfWidgetAnnot widget : this.fieldWidgets) {
                widget.createRenderObjs();
                widget.setDirty(true);
            }
            this.f10rv.invalidate();
        }
    }

    private class ChoiceHandler extends FieldHandler {
        ChoiceHandler(RenderView rv, PdfWidgetAnnot annot) {
            super(rv, annot);
        }

        @Override // com.cerience.reader.app.FormTool.FieldHandler
        protected boolean onTouchUp(Point devPt, MotionEvent event) {
            boolean handled = !this.field.isReadOnly() && super.onTouchUp(devPt, event);
            if (handled) {
                this.f10rv.invalidate();
                showPicker();
            }
            return handled;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void showPicker() {
            int i;
            Object[] options = this.field.getOptArray();
            if (options != null) {
                final String[] items = new String[options.length];
                int length = options.length;
                int i2 = 0;
                int i3 = 0;
                while (i2 < length) {
                    Object obj = options[i2];
                    if (obj instanceof String) {
                        i = i3 + 1;
                        items[i3] = (String) obj;
                    } else {
                        i = i3;
                    }
                    i2++;
                    i3 = i;
                }
                AlertDialog.Builder dlg = new AlertDialog.Builder(this.f10rv.getContext());
                if (this.field.flagIsSet(2097152)) {
                    final boolean[] checkedItems = new boolean[items.length];
                    String[] selected = PdfUtils.getFieldValues(this.field);
                    if (selected != null) {
                        for (String value : selected) {
                            for (int i4 = 0; i4 < items.length; i4++) {
                                String item = items[i4];
                                if (item.startsWith(value)) {
                                    checkedItems[i4] = true;
                                    break;
                                }
                            }
                        }
                    }
                    dlg.setMultiChoiceItems(items, checkedItems, new DialogInterface.OnMultiChoiceClickListener() { // from class: com.cerience.reader.app.FormTool.ChoiceHandler.1
                        @Override // android.content.DialogInterface.OnMultiChoiceClickListener
                        public void onClick(DialogInterface dialog, int which, boolean isChecked) {
                            checkedItems[which] = isChecked;
                        }
                    });
                    dlg.setPositiveButton(C0180R.string.cer_misc_ok, new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.FormTool.ChoiceHandler.2
                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(DialogInterface dialog, int whichButton) {
                            Vector<String> v = new Vector<>();
                            for (int i5 = 0; i5 < checkedItems.length; i5++) {
                                if (checkedItems[i5]) {
                                    v.addElement(ChoiceHandler.this.lookupFieldValue(items[i5]));
                                }
                            }
                            if (v.size() == 1) {
                                ChoiceHandler.this.field.setStringValue(v.elementAt(0));
                            } else if (v.size() > 1) {
                                ChoiceHandler.this.field.setArrayValue((String[]) v.toArray(new String[v.size()]));
                            } else {
                                ChoiceHandler.this.field.setStringValue(null);
                            }
                            ChoiceHandler.this.activeWidget.createRenderObjs();
                            ChoiceHandler.this.activeWidget.setDirty(true);
                            ChoiceHandler.this.f10rv.invalidate();
                        }
                    });
                    dlg.setNegativeButton(C0180R.string.cer_misc_cancel, (DialogInterface.OnClickListener) null);
                } else {
                    dlg.setItems(items, new DialogInterface.OnClickListener() { // from class: com.cerience.reader.app.FormTool.ChoiceHandler.3
                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(DialogInterface dialog, int which) {
                            ChoiceHandler.this.field.setStringValue(ChoiceHandler.this.lookupFieldValue(items[which]));
                            ChoiceHandler.this.activeWidget.createRenderObjs();
                            ChoiceHandler.this.activeWidget.setDirty(true);
                            ChoiceHandler.this.f10rv.invalidate();
                        }
                    });
                }
                dlg.show();
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public String lookupFieldValue(String value) {
            Object[] options = this.field.getOptArray();
            Object[] optExports = this.field.getOptExport();
            if (options == null || optExports == null || optExports[0] == null) {
                return value;
            }
            int index = 0;
            for (Object obj : options) {
                if (((String) obj).equals(value)) {
                    break;
                }
                index++;
            }
            if (index < options.length) {
                return (String) optExports[index];
            }
            return null;
        }
    }

    private class TextHandler extends FieldHandler {
        TextEditor editor;
        int hardKeyboardHidden;
        int orientation;

        TextHandler(RenderView rv, PdfWidgetAnnot widget, TextEditor editor) {
            super(rv, widget);
            this.editor = editor;
            Configuration config = rv.getContext().getResources().getConfiguration();
            this.orientation = config.orientation;
        }

        @Override // com.cerience.reader.app.FormTool.FieldHandler
        protected void draw(Canvas canvas) {
            super.draw(canvas);
            this.editor.draw(canvas);
        }

        @Override // com.cerience.reader.app.FormTool.FieldHandler
        protected boolean onTouchUp(Point devPt, MotionEvent event) {
            boolean handled = super.onTouchUp(devPt, event);
            if (handled && this.hasFocus) {
                this.editor.activate(devPt.x, devPt.y);
                this.f10rv.invalidate();
            }
            return handled;
        }

        @Override // com.cerience.reader.app.FormTool.FieldHandler
        protected void onConfigurationChanged(Configuration newConfig) {
            if (this.hardKeyboardHidden != newConfig.hardKeyboardHidden) {
                this.editor.activate(-1, -1);
            }
            if (this.orientation != newConfig.orientation) {
                this.f10rv.postDelayed(new Runnable() { // from class: com.cerience.reader.app.FormTool.TextHandler.1
                    @Override // java.lang.Runnable
                    public void run() {
                        TextHandler.this.editor.setSoftKeyboardSize(TextHandler.this.editor.calcSoftKeyboardSize());
                        if (TextHandler.this.orientation == 2) {
                            TextHandler.this.editor.scrollToField(false, true);
                        }
                    }
                }, 500L);
            }
            this.hardKeyboardHidden = newConfig.hardKeyboardHidden;
            this.orientation = newConfig.orientation;
        }
    }
}
