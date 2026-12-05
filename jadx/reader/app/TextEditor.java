package com.cerience.reader.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Point;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.Handler;
import android.os.ResultReceiver;
import android.support.v4.view.MotionEventCompat;
import android.text.Editable;
import android.text.InputFilter;
import android.text.Spanned;
import android.text.TextWatcher;
import android.text.method.DateKeyListener;
import android.text.method.DialerKeyListener;
import android.text.method.DigitsKeyListener;
import android.text.method.TimeKeyListener;
import android.util.FloatMath;
import android.view.KeyEvent;
import android.view.ViewGroup;
import android.view.inputmethod.BaseInputConnection;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import com.cerience.reader.blocker.PageRect;
import com.cerience.reader.cpdf.PdfField;
import com.cerience.reader.cpdf.PdfWidgetAnnot;
import com.cerience.reader.cpdf.TextRenderer;
import com.cerience.reader.render.ColorMode;
import com.cerience.reader.render.RenderObj;
import com.cerience.reader.render.TextObj;
import com.cerience.reader.render.XYRect;
import java.util.Vector;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.p004io.IOUtils;

/* JADX INFO: loaded from: classes.dex */
class TextEditor {
    private static final int ACTIVE = 1;
    static final int CHAR_TAB = 9;
    private static final int INACTIVE = 0;
    private static final int PAUSED = 2;
    private TextEditorCallback callback;
    private TextCursor cursor;
    private EditTextProxy editText;
    private boolean handleTextChange;
    private boolean hasCandidatesView;
    private int keyboardSize;

    /* JADX INFO: renamed from: rv */
    private RenderView f24rv;
    private int state;
    private int textPos;
    private boolean typing;
    private PdfWidgetAnnot widget;

    interface TextEditorCallback {
        int getCharObjPos(int i, int i2);

        XYRect getCharRect(int i);

        int getFontHeight();

        boolean handleEditorEvent(int i);

        boolean handleKeyPress(int i, KeyEvent keyEvent);

        boolean hasNextTab();

        boolean textChanged(CharSequence charSequence, int i, int i2);
    }

    TextEditor(RenderView rv, PdfWidgetAnnot widget, TextEditorCallback callback) {
        this.f24rv = rv;
        this.callback = callback;
        this.editText = createEditText(widget);
        setTextPos(-1);
        this.cursor = new TextCursor(this);
        this.handleTextChange = true;
        this.state = 0;
    }

    boolean isEditing() {
        return this.state != 0;
    }

    boolean isScrollableText() {
        PdfField field = this.widget.getField();
        return field.getType() == 2 && field.flagIsClear(8388608) && !this.widget.isAutoFontSizing();
    }

    void setWidget(PdfWidgetAnnot widget) {
        if (widget != this.widget) {
            if (this.widget != null) {
                if (this.widget.isCalculatedField()) {
                    replaceCalculatedFieldValue(StringUtils.EMPTY, "0");
                }
                if (isScrollableText()) {
                    resetTextScroll();
                }
            }
            if (widget != null) {
                this.handleTextChange = false;
                this.widget = widget;
                if (widget.isCalculatedField()) {
                    replaceCalculatedFieldValue("0", StringUtils.EMPTY);
                }
                this.editText.initialize(widget);
                this.cursor.setWidget(widget);
                setTextPos(-1);
                this.handleTextChange = true;
            }
        }
    }

    void setText(String text) {
        if (this.widget != null && this.widget.isTextField() && !this.widget.isCalculatedField()) {
            String newText = String.valueOf(this.editText.getText().toString()) + text;
            this.editText.setText(newText);
        }
    }

    private void replaceCalculatedFieldValue(String match, String replace) {
        PdfField field = this.widget.getField();
        if (field.getType() == 2 && match.equals(this.widget.getDisplayText())) {
            field.setStringValue(replace);
            this.widget.createRenderObjs();
        }
    }

    void setTextPos(int pos) {
        this.textPos = pos;
        if (this.textPos != -1) {
            this.editText.setSelection((this.textPos + 1) / 2);
            scrollTextIntoView(this.textPos);
            this.cursor.calcDevRect();
        }
    }

    void activate(int x, int y) {
        openKeyboard();
        int pos = -1;
        if (this.textPos == -1) {
            pos = this.callback.getCharObjPos(Integer.MAX_VALUE, Integer.MAX_VALUE);
        } else if (x != -1 && y != -1) {
            pos = this.callback.getCharObjPos(x, y);
        }
        if (pos != -1) {
            setTextPos(pos);
            scrollToField(false, false);
        }
        int delay = this.state == 0 ? 1000 : 0;
        this.cursor.start(delay);
        this.state = 1;
    }

    void deactivate() {
        setTextPos(-1);
        this.cursor.stop();
        if (this.state != 0) {
            closeKeyboard();
            removeEditText();
        }
        this.state = 0;
    }

    void pause() {
        if (this.state == 1) {
            this.state = 2;
        }
    }

    protected void openKeyboard() {
        focusEditText();
        InputMethodManager imm = (InputMethodManager) this.f24rv.getContext().getSystemService("input_method");
        if (imm != null) {
            imm.showSoftInput(this.editText, 1, new ResultReceiver(null) { // from class: com.cerience.reader.app.TextEditor.1
                @Override // android.os.ResultReceiver
                protected void onReceiveResult(int resultCode, Bundle resultData) {
                    if (resultCode == 2 || resultCode == 0) {
                        TextEditor.this.editText.postDelayed(new Runnable() { // from class: com.cerience.reader.app.TextEditor.1.1
                            @Override // java.lang.Runnable
                            public void run() {
                                int size = TextEditor.this.calcSoftKeyboardSize();
                                if (TextEditor.this.keyboardSize != size) {
                                    TextEditor.this.setSoftKeyboardSize(size);
                                }
                            }
                        }, 500L);
                    }
                }
            });
        }
    }

    protected void closeKeyboard() {
        InputMethodManager imm = (InputMethodManager) this.f24rv.getContext().getSystemService("input_method");
        if (imm != null) {
            imm.hideSoftInputFromWindow(this.editText.getWindowToken(), 0);
        }
        setSoftKeyboardSize(0);
    }

    boolean isSoftKeyboardVisible() {
        return this.f24rv.getVisibleBottom() < this.f24rv.getHeight();
    }

    void checkKeyboardVisibility() {
        if (this.keyboardSize > 0 && !isSoftKeyboardVisible()) {
            setSoftKeyboardSize(0);
        }
    }

    protected int calcSoftKeyboardSize() {
        int visBottom = this.f24rv.getVisibleBottom();
        int viewBottom = this.f24rv.getHeight() + this.f24rv.getVisibleTop();
        if (viewBottom == visBottom) {
            return 0;
        }
        return (viewBottom - 1) - visBottom;
    }

    protected int getSoftKeyboardSize() {
        return this.keyboardSize;
    }

    protected void setSoftKeyboardSize(int size) {
        this.keyboardSize = size;
        int pageNum = this.widget.getPageNum();
        if (this.keyboardSize > 0) {
            XYRect pageR = this.f24rv.getRenderState().f22rc.getDevRect(pageNum);
            boolean scrolled = false;
            if (this.f24rv.getClientHeight() < pageR.height || this.f24rv.getRenderState().f22rc.isHorizontalLayout()) {
                boolean scrollToTop = this.f24rv.getHeight() > pageR.height;
                scrolled = scrollToField(scrollToTop, false);
            }
            if (!scrolled) {
                this.f24rv.scrollToPage(pageNum, true);
                return;
            }
            return;
        }
        this.state = 2;
        this.hasCandidatesView = false;
        if (pageNum == this.f24rv.getRenderState().f22rc.getMostVisiblePage(null)) {
            if (this.f24rv.getRenderState().f22rc.isVerticalLayout()) {
                this.f24rv.scrollToPage(pageNum, true);
            } else {
                this.f24rv.scrollDelta(0, 0, 0);
            }
        }
    }

    protected boolean isTyping() {
        return this.typing;
    }

    protected void setTyping(boolean typing) {
        this.typing = typing;
    }

    public boolean handleKeyPress(int keyCode, KeyEvent event) {
        boolean handled = this.callback.handleKeyPress(keyCode, event);
        if (!handled) {
            if (keyCode == 21) {
                setTextPos(this.textPos >= 2 ? this.textPos - 2 : 0);
                handled = true;
            } else if (keyCode == 22) {
                String text = this.widget.getDisplayText();
                if (text != null) {
                    int length = text.length();
                    int maxPos = length == 0 ? 0 : (length * 2) - 1;
                    if (this.textPos + 2 < maxPos) {
                        maxPos = this.textPos + 2;
                    }
                    setTextPos(maxPos);
                }
                handled = true;
            } else if (keyCode == 66 && this.widget.getField().flagIsSet(4096)) {
                Editable editable = this.editText.getEditableText();
                if (editable != null && this.widget.allowTextInput(IOUtils.LINE_SEPARATOR_UNIX)) {
                    editable.insert((this.textPos + 1) / 2, IOUtils.LINE_SEPARATOR_UNIX);
                }
                handled = true;
            }
        }
        if (handled && isEditing()) {
            this.cursor.invalidate(true);
        }
        return handled;
    }

    void draw(Canvas canvas) {
        if (this.state != 0) {
            this.cursor.draw(canvas);
        }
    }

    protected EditTextProxy createEditText(PdfWidgetAnnot widget) {
        EditTextProxy et = new EditTextProxy(this.f24rv.getContext(), widget, this);
        et.addTextChangedListener(new TextWatcher() { // from class: com.cerience.reader.app.TextEditor.2
            private boolean checkForCandidatesView = false;
            private char prevChar;

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable s) {
                if (TextEditor.this.handleTextChange && TextEditor.this.keyboardSize > 0 && !TextEditor.this.hasCandidatesView && this.checkForCandidatesView) {
                    TextEditor.this.editText.postDelayed(new Runnable() { // from class: com.cerience.reader.app.TextEditor.2.1
                        @Override // java.lang.Runnable
                        public void run() {
                            int curSize = TextEditor.this.calcSoftKeyboardSize();
                            if (curSize > TextEditor.this.keyboardSize) {
                                TextEditor.this.hasCandidatesView = true;
                                TextEditor.this.setSoftKeyboardSize(curSize);
                            }
                        }
                    }, 500L);
                }
            }

            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                boolean z = false;
                if (TextEditor.this.handleTextChange) {
                    CharSequence newText = s.subSequence(start, start + count).toString();
                    if (TextEditor.this.callback.textChanged(newText, start, before)) {
                        int pos = ((newText.length() + start) * 2) - 1;
                        TextEditor textEditor = TextEditor.this;
                        if (pos == -1) {
                            pos = 0;
                        }
                        textEditor.setTextPos(pos);
                        TextEditor.this.typing = true;
                        TextEditor.this.scrollToField(false, false);
                        TextEditor.this.f24rv.invalidate();
                        if (!TextEditor.this.hasCandidatesView && TextEditor.this.keyboardSize > 0 && before == 0 && count == 1) {
                            char curChar = s.charAt(start);
                            if (curChar != ' ' && this.prevChar == ' ') {
                                z = true;
                            }
                            this.checkForCandidatesView = z;
                            this.prevChar = curChar;
                        }
                    }
                }
            }
        });
        addEditText(et);
        return et;
    }

    protected void addEditText(EditText et) {
        ViewGroup layout = (ViewGroup) this.f24rv.getParent();
        layout.addView(et);
        this.f24rv.bringToFront();
    }

    protected void removeEditText() {
        this.f24rv.bringToFront();
        ((ViewGroup) this.f24rv.getParent()).removeView(this.editText);
        this.editText.terminate();
    }

    protected void focusEditText() {
        this.editText.requestFocus();
        this.editText.setSelection((this.textPos + 1) / 2);
    }

    protected void scrollTextIntoView(int pos) {
        if (isScrollableText()) {
            Vector<RenderObj> renderObjs = this.widget.getRenderObjs();
            TextRenderer renderer = (TextRenderer) this.widget.getRenderer();
            XYRect textR = renderer.getTextRect();
            XYRect charDevR = this.callback.getCharRect(pos);
            boolean multiLineText = this.widget.getField().flagIsSet(4096);
            int dx = 0;
            if (!multiLineText) {
                int charX2 = charDevR.f166x + charDevR.width;
                int right = textR.f166x + textR.width;
                if (charX2 > right) {
                    dx = right - charX2;
                }
            }
            int dy = 0;
            if (multiLineText) {
                int charY1 = charDevR.f167y;
                int charY2 = charDevR.f167y + charDevR.height;
                int top = textR.f167y;
                int bottom = textR.f167y + textR.height;
                if (charY1 < top || bottom < charY2) {
                    int size = renderObjs.size();
                    int[] textYs = new int[size];
                    int index = 0;
                    for (RenderObj obj : renderObjs) {
                        if (obj instanceof TextObj) {
                            textYs[index] = ((TextObj) obj).userBBox.f167y;
                            index++;
                        }
                    }
                    if (charY1 >= top) {
                        for (int y : textYs) {
                            if (textR.height + y >= charY2) {
                                dy = textR.f167y - y;
                                break;
                            }
                        }
                    } else {
                        for (int y2 : textYs) {
                            if (y2 >= charY1) {
                                dy = textR.f167y - y2;
                                break;
                            }
                        }
                    }
                }
            }
            if (dx != 0 || dy != 0) {
                for (RenderObj obj2 : renderObjs) {
                    if (obj2 instanceof TextObj) {
                        TextObj textObj = (TextObj) obj2;
                        textObj.userBBox.f167y += dy;
                        int xySize = textObj.getUserPtsSize();
                        int j = 0;
                        while (j < xySize) {
                            int[] iArr = textObj.xyUserPts;
                            int j2 = j + 1;
                            iArr[j] = iArr[j] + dx;
                            int[] iArr2 = textObj.xyUserPts;
                            j = j2 + 1;
                            iArr2[j2] = iArr2[j2] + dy;
                        }
                    }
                }
                ((TextRenderer) this.widget.getRenderer()).translateCharObjs(dx, dy);
            }
        }
    }

    protected void resetTextScroll() {
        if (this.widget.getField().flagIsSet(4096)) {
            Vector<RenderObj> renderObjs = this.widget.getRenderObjs();
            TextRenderer renderer = (TextRenderer) this.widget.getRenderer();
            int dy = 0;
            for (RenderObj obj : renderObjs) {
                if (obj instanceof TextObj) {
                    dy = renderer.getTextRect().f167y - ((TextObj) obj).userBBox.f167y;
                    break;
                }
            }
            if (dy > 0) {
                for (RenderObj obj2 : renderObjs) {
                    if (obj2 instanceof TextObj) {
                        TextObj textObj = (TextObj) obj2;
                        textObj.userBBox.f167y += dy;
                        int xySize = textObj.getUserPtsSize();
                        for (int i = 1; i < xySize; i += 2) {
                            int[] iArr = textObj.xyUserPts;
                            iArr[i] = iArr[i] + dy;
                        }
                    }
                }
                renderer.translateCharObjs(0, dy);
                return;
            }
            return;
        }
        for (RenderObj obj3 : this.widget.getRenderObjs()) {
            if (obj3 instanceof TextObj) {
                TextObj textObj2 = (TextObj) obj3;
                TextRenderer renderer2 = (TextRenderer) this.widget.getRenderer();
                XYRect textR = renderer2.getTextRect();
                if (textObj2.xyUserPts[0] < textR.f166x) {
                    int dx = textR.f166x - textObj2.xyUserPts[0];
                    int xySize2 = textObj2.getUserPtsSize();
                    for (int i2 = 0; i2 < xySize2; i2 += 2) {
                        int[] iArr2 = textObj2.xyUserPts;
                        iArr2[i2] = iArr2[i2] + dx;
                    }
                    renderer2.translateCharObjs(dx, 0);
                    return;
                }
            }
        }
    }

    protected boolean scrollToField(boolean scrollToTop, boolean scrollToRight) {
        XYRect devR = this.callback.getCharRect(this.textPos);
        int x2 = (devR.f166x + devR.width) - 1;
        int y2 = (devR.f167y + devR.height) - 1;
        int pageNum = this.widget.getPageNum();
        Rect pageDevR = this.f24rv.getPageRect(pageNum, new XYRect(0, 0, this.f24rv.getClientWidth(), this.f24rv.getClientHeight()));
        int xOffset = 0;
        int fontHeight = this.callback.getFontHeight();
        if (devR.f166x < pageDevR.left) {
            xOffset = (devR.f166x - fontHeight) - pageDevR.left;
        } else if (x2 > pageDevR.right) {
            int xOffset2 = (x2 + fontHeight) - pageDevR.right;
            xOffset = Math.min(xOffset2, devR.f166x - pageDevR.left);
        }
        if (scrollToRight) {
            XYRect widgetDevR = this.widget.getDevRect();
            int widgetX2 = widgetDevR.f166x + (widgetDevR.width - 1);
            if (widgetX2 > pageDevR.right) {
                int xOffset3 = (widgetX2 + 10) - pageDevR.right;
                xOffset = Math.min(xOffset3, (devR.f166x - fontHeight) - pageDevR.left);
            }
        }
        int yOffset = 0;
        int yPad = (fontHeight * 3) / 2;
        if (devR.f167y < pageDevR.top) {
            yOffset = (devR.f167y - yPad) - pageDevR.top;
        } else {
            Point keyboard = this.f24rv.getPagePoint(pageNum, 0.0f, this.f24rv.getVisibleBottom() - this.f24rv.getVisibleTop());
            if (y2 > keyboard.y) {
                yOffset = (y2 + yPad) - keyboard.y;
            }
        }
        if (scrollToTop) {
            Point minOffset = this.f24rv.getPagePoint(pageNum, 0.0f, 5.0f);
            if (yOffset < (-minOffset.y)) {
                yOffset = -minOffset.y;
            }
        }
        if (xOffset != 0 || yOffset != 0) {
            pageDevR.offset(xOffset, yOffset);
            Vector<XYRect> v = new Vector<>();
            v.addElement(new XYRect(pageDevR.left, pageDevR.top, pageDevR.width(), pageDevR.height()));
            PageRect pageRect = new PageRect(v, 3);
            this.f24rv.ensureVisible(pageRect);
            return true;
        }
        return false;
    }

    private class EditTextProxy extends EditText {
        protected boolean allowInputConnection;
        private TextEditor editor;
        protected boolean lengthOverride;

        EditTextProxy(Context context, PdfWidgetAnnot widget, TextEditor editor) {
            super(context);
            this.editor = editor;
            initialize(widget);
            int options = calcImeOptions(widget.getField());
            setImeOptions(options);
        }

        @Override // android.widget.TextView, android.view.View
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            setMeasuredDimension(Integer.MAX_VALUE, 100);
        }

        @Override // android.widget.TextView, android.view.View, android.view.KeyEvent.Callback
        public boolean onKeyDown(int keyCode, KeyEvent event) {
            if (this.editor.handleKeyPress(keyCode, event)) {
                return true;
            }
            return super.onKeyDown(keyCode, event);
        }

        @Override // android.widget.TextView, android.view.View, android.view.KeyEvent.Callback
        public boolean onKeyUp(int keyCode, KeyEvent event) {
            int uc = event.getUnicodeChar();
            boolean isTab = uc == 9 || keyCode == 61;
            if (isTab || keyCode == 66) {
                return true;
            }
            return super.onKeyUp(keyCode, event);
        }

        @Override // android.widget.TextView, android.view.View
        public InputConnection onCreateInputConnection(EditorInfo outAttrs) {
            if (this.allowInputConnection) {
                outAttrs.imeOptions = calcImeOptions(TextEditor.this.widget.getField());
                outAttrs.inputType = calcInputType(TextEditor.this.widget);
                return new MyInputConnection();
            }
            return null;
        }

        @Override // android.widget.TextView, android.view.View
        public boolean onCheckIsTextEditor() {
            return this.allowInputConnection;
        }

        boolean allowLengthOverride() {
            return this.lengthOverride;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void initialize(PdfWidgetAnnot widget) {
            this.allowInputConnection = true;
            setInputFilters(widget);
            setRawInputType(calcInputType(widget));
            this.lengthOverride = true;
            setText(widget.getDisplayText());
            this.lengthOverride = false;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void terminate() {
            this.allowInputConnection = false;
        }

        private int calcImeOptions(PdfField field) {
            if (field.flagIsClear(4096)) {
                if (TextEditor.this.callback.hasNextTab()) {
                    int options = 268435456 | 5;
                    return options;
                }
                int options2 = 268435456 | 6;
                return options2;
            }
            return 268435456;
        }

        private int calcInputType(PdfWidgetAnnot widget) {
            int formatType = widget.getFormatType();
            if (widget.getField().flagIsSet(4096)) {
                return 147457;
            }
            if (formatType == 1) {
                return 12290;
            }
            if (formatType == 3) {
                return 20;
            }
            if (formatType == 4) {
                return 36;
            }
            if (formatType == 5 || formatType == 6) {
                return 2;
            }
            if (formatType == 7) {
                return 3;
            }
            if (formatType == 8) {
                return 2;
            }
            return 16385;
        }

        private void setInputFilters(PdfWidgetAnnot widget) {
            Vector<InputFilter> filters = new Vector<>();
            int formatType = widget.getFormatType();
            if (widget.getField().getMaxLength() != 0) {
                filters.addElement(new MyLengthFilter(this, widget.getField().getMaxLength()));
            } else if (widget.getFormatType() == 8) {
                filters.addElement(new MyLengthFilter(this, 11));
            } else if (widget.getFormatType() == 5) {
                filters.addElement(new MyLengthFilter(this, 5));
            } else if (widget.getFormatType() == 6) {
                filters.addElement(new MyLengthFilter(this, 10));
            }
            if (formatType == 1) {
                filters.addElement(new DigitsKeyListener(true, true));
            } else if (formatType == 3) {
                filters.addElement(new DateKeyListener());
            } else if (formatType == 4) {
                filters.addElement(new TimeKeyListener());
            } else if (formatType == 7) {
                filters.addElement(new DialerKeyListener());
            } else if (formatType == 5) {
                filters.addElement(new DigitsKeyListener());
            } else if (formatType == 6) {
                filters.addElement(new DashedNumberKeyListener(this, 9, 1));
            } else if (formatType == 8) {
                filters.addElement(new DashedNumberKeyListener(this, 9, 2));
            }
            InputFilter[] array = new InputFilter[filters.size()];
            setFilters((InputFilter[]) filters.toArray(array));
        }

        private class MyInputConnection extends BaseInputConnection {
            MyInputConnection() {
                super(EditTextProxy.this, true);
            }

            @Override // android.view.inputmethod.BaseInputConnection, android.view.inputmethod.InputConnection
            public boolean sendKeyEvent(KeyEvent event) {
                boolean handled = super.sendKeyEvent(event);
                return handled;
            }

            @Override // android.view.inputmethod.BaseInputConnection, android.view.inputmethod.InputConnection
            public boolean performEditorAction(int actionCode) {
                return (actionCode == 5 || actionCode == 6) ? TextEditor.this.callback.handleEditorEvent(actionCode) : super.performEditorAction(actionCode);
            }

            @Override // android.view.inputmethod.BaseInputConnection, android.view.inputmethod.InputConnection
            public boolean setComposingText(CharSequence text, int newCursorPosition) {
                if (TextEditor.this.widget.allowTextInput(text.toString())) {
                    super.setComposingText(text, newCursorPosition);
                    return true;
                }
                return true;
            }

            @Override // android.view.inputmethod.BaseInputConnection, android.view.inputmethod.InputConnection
            public boolean commitText(CharSequence text, int newCursorPosition) {
                if (text.equals("\t")) {
                    return TextEditor.this.callback.handleEditorEvent(5);
                }
                if (TextEditor.this.widget.allowTextInput(text.toString())) {
                    return super.commitText(text, newCursorPosition);
                }
                return true;
            }

            @Override // android.view.inputmethod.BaseInputConnection
            public Editable getEditable() {
                return EditTextProxy.this.getEditableText();
            }
        }

        private class MyLengthFilter extends InputFilter.LengthFilter {
            private EditTextProxy editText;

            MyLengthFilter(EditTextProxy editText, int maxLength) {
                super(maxLength);
                this.editText = editText;
            }

            @Override // android.text.InputFilter.LengthFilter, android.text.InputFilter
            public CharSequence filter(CharSequence source, int start, int end, Spanned dest, int dstart, int dend) {
                if (this.editText.allowLengthOverride()) {
                    return null;
                }
                return super.filter(source, start, end, dest, dstart, dend);
            }
        }

        private class DashedNumberKeyListener extends DigitsKeyListener {
            private EditTextProxy editText;
            private int maxDashes;
            private int maxNumbers;

            DashedNumberKeyListener(EditTextProxy editText, int maxNumbers, int maxDashes) {
                this.editText = editText;
                this.maxNumbers = maxNumbers;
                this.maxDashes = maxDashes;
            }

            @Override // android.text.method.DigitsKeyListener, android.text.method.NumberKeyListener, android.text.InputFilter
            public CharSequence filter(CharSequence source, int start, int end, Spanned dest, int dstart, int dend) {
                if (this.editText.allowLengthOverride()) {
                    return null;
                }
                int dashes = 0;
                int numbers = 0;
                int invalids = 0;
                for (int i = start; i < end; i++) {
                    char ch = source.charAt(i);
                    if (ch == '-') {
                        dashes++;
                    } else if (Character.isDigit(ch)) {
                        numbers++;
                    } else {
                        invalids++;
                    }
                }
                if (invalids != 0) {
                    return StringUtils.EMPTY;
                }
                for (int i2 = 0; i2 < dstart; i2++) {
                    char ch2 = dest.charAt(i2);
                    if (ch2 == '-') {
                        dashes++;
                    } else {
                        numbers++;
                    }
                }
                int destLen = dest.length();
                for (int i3 = dend; i3 < destLen; i3++) {
                    char ch3 = dest.charAt(i3);
                    if (ch3 == '-') {
                        dashes++;
                    } else {
                        numbers++;
                    }
                }
                if (dashes <= this.maxDashes && numbers <= this.maxNumbers) {
                    return null;
                }
                return StringUtils.EMPTY;
            }
        }
    }

    private class TextCursor {
        private Handler cursorHandler = new Handler();
        private boolean cursorOn;
        private Runnable cursorTask;
        private TextEditor editor;
        private int luminance;
        private XYRect visDevRect;
        private PdfWidgetAnnot widget;

        TextCursor(TextEditor editor) {
            this.editor = editor;
        }

        void start(int startdelay) {
            if (this.cursorTask == null) {
                this.cursorTask = new Runnable() { // from class: com.cerience.reader.app.TextEditor.TextCursor.1
                    @Override // java.lang.Runnable
                    public void run() {
                        TextCursor.this.invalidate(false);
                        TextCursor.this.cursorHandler.postDelayed(this, 500L);
                    }
                };
            }
            this.cursorHandler.removeCallbacks(this.cursorTask);
            this.cursorHandler.postDelayed(this.cursorTask, startdelay);
        }

        void stop() {
            this.cursorHandler.removeCallbacks(this.cursorTask);
            this.cursorTask = null;
        }

        void setWidget(PdfWidgetAnnot widget) {
            this.widget = widget;
            this.luminance = calcLuminance();
        }

        void invalidate(boolean isKeyPress) {
            boolean redraw = (!this.cursorOn && this.editor.isTyping()) || !this.editor.isTyping() || isKeyPress;
            if (this.editor.isTyping() | isKeyPress) {
                this.cursorOn = true;
            } else {
                this.cursorOn = this.cursorOn ? false : true;
            }
            if (redraw) {
                TextEditor.this.f24rv.invalidate();
                if (this.cursorOn) {
                    this.editor.checkKeyboardVisibility();
                }
            }
            this.editor.setTyping(false);
        }

        void calcDevRect() {
            this.visDevRect = TextEditor.this.callback.getCharRect(TextEditor.this.textPos == -1 ? 0 : TextEditor.this.textPos);
            if (TextEditor.this.textPos % 2 != 0) {
                this.visDevRect.f166x += this.visDevRect.width - 1;
            }
            this.visDevRect.width = 0;
            int cursorHeight = TextEditor.this.callback.getFontHeight();
            int y1 = this.visDevRect.f167y + ((cursorHeight - this.visDevRect.height) / 2);
            XYRect clipRect = ((TextRenderer) this.widget.getRenderer()).getTextRect();
            int y2 = Math.min(y1 + cursorHeight, (clipRect.f167y + clipRect.height) - 1);
            int y3 = Math.max(y1, clipRect.f167y);
            this.visDevRect.f167y = y3;
            this.visDevRect.height = Math.max(0, y2 - y3);
            this.visDevRect.f166x = Math.min(this.visDevRect.f166x, (clipRect.f166x + clipRect.width) - 1);
            invalidate(false);
        }

        void draw(Canvas canvas) {
            if (TextEditor.this.state != 0 && this.cursorOn) {
                Paint paint = new Paint();
                if (this.luminance < 130) {
                    paint.setColor(ColorMode.NIGHT_FORE_COLOR);
                } else {
                    paint.setColor(-16777216);
                }
                paint.setStyle(Paint.Style.STROKE);
                float scale = TextEditor.this.f24rv.getRenderState().f22rc.hDevDPI / TextEditor.this.f24rv.getRenderState().f22rc.hUserDPI;
                float strokeWidth = Math.min(3.0f, 0.8f + scale);
                paint.setStrokeWidth(strokeWidth);
                int halfWidth = Math.max(((int) strokeWidth) / 2, 1);
                Rect cursorR = TextEditor.this.f24rv.getScreenRect(this.widget.getPageNum(), this.visDevRect);
                int x = cursorR.left + halfWidth;
                canvas.drawLine(x, cursorR.top, x, cursorR.bottom, paint);
            }
        }

        protected int calcLuminance() {
            boolean invert = false;
            int color = this.widget.getFillColor().intValue();
            if (color == 0) {
                color = this.widget.getForeColor().intValue();
                invert = true;
            }
            int red = (color >> 16) & MotionEventCompat.ACTION_MASK;
            int green = (color >> 8) & MotionEventCompat.ACTION_MASK;
            int blue = color & MotionEventCompat.ACTION_MASK;
            float value = (((red * red) * 241) / 1000) + (((green * green) * 691) / 1000) + (((blue * blue) * 68) / 1000);
            int lum = (int) FloatMath.sqrt(value);
            return invert ? 255 - lum : lum;
        }
    }
}
