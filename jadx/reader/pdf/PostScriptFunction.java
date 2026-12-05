package com.cerience.reader.pdf;

import java.util.Arrays;
import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
class PostScriptFunction extends Function {
    private static final String[] opNames = {"abs", "add", "and", "atan", "bitshift", "ceiling", "copy", "cos", "cvi", "cvr", "div", "dup", "eq", "exch", "exp", "false", "floor", "ge", "gt", "idiv", "index", "le", "ln", "log", "lt", "mod", "mul", "ne", "neg", "not", "or", "pop", "roll", "round", "sin", "sqrt", "sub", "true", "truncate", "xor"};
    private Vector<Object> code;
    private StringBuffer codeString;

    private static class PSStack {
        private Vector<Object> stack = new Vector<>();

        PSStack() {
        }

        void pushBool(boolean booln) {
            this.stack.add(new Boolean(booln));
        }

        void pushInt(int intg) {
            this.stack.add(new Integer(intg));
        }

        void pushReal(double real) {
            this.stack.add(new Double(real));
        }

        boolean popBool() {
            if (!checkUnderflow()) {
                return false;
            }
            Object obj = this.stack.remove(this.stack.size() - 1);
            if (!(obj instanceof Boolean)) {
                PDFError.error(-1, "Type mismatch in PostScript function");
                return false;
            }
            return ((Boolean) obj).booleanValue();
        }

        int popInt() {
            if (!checkUnderflow()) {
                return 0;
            }
            Object obj = this.stack.remove(this.stack.size() - 1);
            if (!(obj instanceof Integer)) {
                PDFError.error(-1, "Type mismatch in PostScript function");
                return 0;
            }
            return ((Integer) obj).intValue();
        }

        double popNum() {
            if (!checkUnderflow()) {
                return 0.0d;
            }
            Object obj = this.stack.remove(this.stack.size() - 1);
            if (!(obj instanceof Number)) {
                PDFError.error(-1, "Type mismatch in PostScript function");
                return 0.0d;
            }
            return ((Number) obj).doubleValue();
        }

        boolean topIsInt() {
            return this.stack.size() >= 1 && (this.stack.lastElement() instanceof Integer);
        }

        boolean topTwoAreInts() {
            return this.stack.size() >= 2 && (this.stack.lastElement() instanceof Integer) && (this.stack.elementAt(this.stack.size() + (-2)) instanceof Integer);
        }

        boolean topIsReal() {
            return this.stack.size() >= 1 && (this.stack.lastElement() instanceof Double);
        }

        boolean topTwoAreNums() {
            return this.stack.size() >= 2 && (this.stack.lastElement() instanceof Number) && (this.stack.elementAt(this.stack.size() + (-2)) instanceof Number);
        }

        void copy(int n) {
            if (this.stack.size() < n) {
                PDFError.error(-1, "Stack underflow in PostScript function");
                return;
            }
            for (int i = 0; i < n; i++) {
                this.stack.add(this.stack.elementAt(this.stack.size() - n));
            }
        }

        void roll(int n, int j) {
            int j2;
            if (j >= 0) {
                j2 = j % n;
            } else {
                j2 = (-j) % n;
                if (j2 != 0) {
                    j2 = n - j2;
                }
            }
            int sz = this.stack.size();
            if (n > 0 && n <= sz && j2 != 0) {
                for (int i = 0; i < j2; i++) {
                    Object obj = this.stack.remove(sz - 1);
                    this.stack.add(sz - n, obj);
                }
            }
        }

        void index(int i) {
            if (i >= this.stack.size()) {
                PDFError.error(-1, "Stack underflow in PostScript function");
            } else {
                Object obj = this.stack.elementAt((this.stack.size() - 1) - i);
                this.stack.add(obj);
            }
        }

        void pop() {
            if (checkUnderflow()) {
                this.stack.remove(this.stack.size() - 1);
            }
        }

        private boolean checkUnderflow() {
            if (this.stack.size() != 0) {
                return true;
            }
            PDFError.error(-1, "Stack underflow in PostScript function");
            return false;
        }
    }

    static PostScriptFunction parse(Object funcObj, PDFDict dict) {
        PostScriptFunction func = new PostScriptFunction();
        if (!func.init(dict)) {
            return null;
        }
        if (!func.hasRange) {
            PDFError.error(-1, "Type 4 function is missing range");
            return null;
        }
        if (!(funcObj instanceof PDFStream)) {
            PDFError.error(-1, "Type 4 function isn't a stream");
            return null;
        }
        PDFStream str = (PDFStream) funcObj;
        func.codeString = new StringBuffer();
        str.reset();
        String tok = func.getToken(str);
        if (tok == null || tok != "{") {
            PDFError.error(-1, "Expected '{' at start of PostScript function");
            str.close();
            return null;
        }
        func.code = new Vector<>();
        if (!func.parseCode(str)) {
            str.close();
            return null;
        }
        str.close();
        return func;
    }

    PostScriptFunction() {
    }

    @Override // com.cerience.reader.pdf.Function
    int getType() {
        return 4;
    }

    @Override // com.cerience.reader.pdf.Function
    void transform(double[] in, double[] out) {
        PSStack stack = new PSStack();
        for (int i = 0; i < this.f56m; i++) {
            stack.pushReal(in[i]);
        }
        exec(stack, 0);
        for (int i2 = this.f57n - 1; i2 >= 0; i2--) {
            out[i2] = stack.popNum();
            if (out[i2] < this.range[i2][0]) {
                out[i2] = this.range[i2][0];
            } else if (out[i2] > this.range[i2][1]) {
                out[i2] = this.range[i2][1];
            }
        }
    }

    boolean parseCode(PDFStream str) {
        int elsePtr;
        while (true) {
            String tok = getToken(str);
            if (tok == null) {
                PDFError.error(-1, "Unexpected end of PostScript function stream");
                return false;
            }
            char c = tok.charAt(0);
            if ((c >= '0' && c <= '9') || c == '.' || c == '-') {
                boolean isReal = false;
                for (int i = 1; i < tok.length(); i++) {
                    if (tok.charAt(i) == '.') {
                        isReal = true;
                        break;
                    }
                }
                if (isReal) {
                    try {
                        this.code.add(Double.valueOf(tok));
                    } catch (NumberFormatException e) {
                        this.code.add(new Integer(0));
                    }
                } else {
                    this.code.add(Integer.valueOf(tok));
                }
            } else if (tok == "{") {
                int opPtr = this.code.size();
                this.code.add(null);
                this.code.add(null);
                this.code.add(null);
                if (!parseCode(str)) {
                    return false;
                }
                String tok2 = getToken(str);
                if (tok2 == null) {
                    PDFError.error(-1, "Unexpected end of PostScript function stream");
                    return false;
                }
                if (tok2 == "{") {
                    elsePtr = this.code.size();
                    if (!parseCode(str)) {
                        return false;
                    }
                    tok2 = getToken(str);
                    if (tok2 == null) {
                        PDFError.error(-1, "Unexpected end of PostScript function stream");
                        return false;
                    }
                } else {
                    elsePtr = -1;
                }
                if (tok2 == "if") {
                    if (elsePtr >= 0) {
                        PDFError.error(-1, "Got 'if' operator with two blocks in PostScript function");
                        return false;
                    }
                    this.code.set(opPtr, "if");
                    this.code.set(opPtr + 2, new Integer(this.code.size()));
                } else if (tok2 == "ifelse") {
                    if (elsePtr < 0) {
                        PDFError.error(-1, "Got 'ifelse' operator with one blocks in PostScript function");
                        return false;
                    }
                    this.code.set(opPtr, "ifelse");
                    this.code.set(opPtr + 1, new Integer(elsePtr));
                    this.code.set(opPtr + 2, new Integer(this.code.size()));
                } else {
                    PDFError.error(-1, "Expected if/ifelse operator in PostScript function");
                    return false;
                }
            } else {
                if (tok == "}") {
                    this.code.add("}");
                    return true;
                }
                if (Arrays.binarySearch(opNames, tok) < 0) {
                    PDFError.error(-1, "Unknown operator '" + tok + "' in PostScript function");
                    return false;
                }
                this.code.add(tok);
            }
        }
    }

    String getToken(PDFStream str) {
        int c;
        StringBuffer buf = new StringBuffer();
        boolean comment = false;
        while (true) {
            c = str.getChar();
            if (c == -1) {
                break;
            }
            this.codeString.append((char) c);
            if (comment) {
                if (c == 13 || c == 10) {
                    comment = false;
                }
            } else if (c == 37) {
                comment = true;
            } else if (!Lexer.isSpace(c)) {
                break;
            }
        }
        if (c == 123 || c == 125) {
            buf.append((char) c);
        } else if ((c >= 48 && c <= 57) || c == 46 || c == 45) {
            while (true) {
                buf.append((char) c);
                c = str.lookChar();
                if (c == -1 || !((c >= 48 && c <= 57) || c == 46 || c == 45)) {
                    break;
                }
                str.getChar();
                this.codeString.append((char) c);
            }
        } else {
            while (true) {
                buf.append((char) c);
                c = str.lookChar();
                if (c == -1 || ((c < 48 || c > 57) && ((c < 65 || c > 90) && (c < 97 || c > 122)))) {
                    break;
                }
                str.getChar();
                this.codeString.append((char) c);
            }
        }
        return buf.toString().intern();
    }

    void exec(PSStack stack, int codePtr) {
        Object codeObj;
        while (true) {
            int codePtr2 = codePtr + 1;
            codeObj = this.code.elementAt(codePtr);
            if (!(codeObj instanceof Integer)) {
                if (!(codeObj instanceof Double)) {
                    if (codeObj != "abs") {
                        if (codeObj != "add") {
                            if (codeObj == "and") {
                                if (stack.topTwoAreInts()) {
                                    int i2 = stack.popInt();
                                    int i1 = stack.popInt();
                                    stack.pushInt(i1 & i2);
                                    codePtr = codePtr2;
                                } else {
                                    boolean b2 = stack.popBool();
                                    boolean b1 = stack.popBool();
                                    stack.pushBool(b1 && b2);
                                    codePtr = codePtr2;
                                }
                            } else if (codeObj != "atan") {
                                if (codeObj != "bitshift") {
                                    if (codeObj != "ceiling") {
                                        if (codeObj != "copy") {
                                            if (codeObj != "cos") {
                                                if (codeObj != "cvi") {
                                                    if (codeObj != "cvr") {
                                                        if (codeObj != "div") {
                                                            if (codeObj != "dup") {
                                                                if (codeObj == "eq") {
                                                                    if (stack.topTwoAreInts()) {
                                                                        int i3 = stack.popInt();
                                                                        int i4 = stack.popInt();
                                                                        stack.pushBool(i4 == i3);
                                                                        codePtr = codePtr2;
                                                                    } else if (stack.topTwoAreNums()) {
                                                                        double r2 = stack.popNum();
                                                                        double r1 = stack.popNum();
                                                                        stack.pushBool(r1 == r2);
                                                                        codePtr = codePtr2;
                                                                    } else {
                                                                        boolean b3 = stack.popBool();
                                                                        boolean b4 = stack.popBool();
                                                                        stack.pushBool(b4 == b3);
                                                                        codePtr = codePtr2;
                                                                    }
                                                                } else if (codeObj != "exch") {
                                                                    if (codeObj != "exp") {
                                                                        if (codeObj != "false") {
                                                                            if (codeObj != "floor") {
                                                                                if (codeObj == "ge") {
                                                                                    if (stack.topTwoAreInts()) {
                                                                                        int i5 = stack.popInt();
                                                                                        int i6 = stack.popInt();
                                                                                        stack.pushBool(i6 >= i5);
                                                                                        codePtr = codePtr2;
                                                                                    } else {
                                                                                        double r3 = stack.popNum();
                                                                                        double r4 = stack.popNum();
                                                                                        stack.pushBool(r4 >= r3);
                                                                                        codePtr = codePtr2;
                                                                                    }
                                                                                } else if (codeObj == "gt") {
                                                                                    if (stack.topTwoAreInts()) {
                                                                                        int i7 = stack.popInt();
                                                                                        int i8 = stack.popInt();
                                                                                        stack.pushBool(i8 > i7);
                                                                                        codePtr = codePtr2;
                                                                                    } else {
                                                                                        double r5 = stack.popNum();
                                                                                        double r6 = stack.popNum();
                                                                                        stack.pushBool(r6 > r5);
                                                                                        codePtr = codePtr2;
                                                                                    }
                                                                                } else if (codeObj != "idiv") {
                                                                                    if (codeObj != "index") {
                                                                                        if (codeObj == "le") {
                                                                                            if (stack.topTwoAreInts()) {
                                                                                                int i9 = stack.popInt();
                                                                                                int i10 = stack.popInt();
                                                                                                stack.pushBool(i10 <= i9);
                                                                                                codePtr = codePtr2;
                                                                                            } else {
                                                                                                double r7 = stack.popNum();
                                                                                                double r8 = stack.popNum();
                                                                                                stack.pushBool(r8 <= r7);
                                                                                                codePtr = codePtr2;
                                                                                            }
                                                                                        } else if (codeObj != "ln") {
                                                                                            if (codeObj != "log") {
                                                                                                if (codeObj == "lt") {
                                                                                                    if (stack.topTwoAreInts()) {
                                                                                                        int i11 = stack.popInt();
                                                                                                        int i12 = stack.popInt();
                                                                                                        stack.pushBool(i12 < i11);
                                                                                                        codePtr = codePtr2;
                                                                                                    } else {
                                                                                                        double r9 = stack.popNum();
                                                                                                        double r10 = stack.popNum();
                                                                                                        stack.pushBool(r10 < r9);
                                                                                                        codePtr = codePtr2;
                                                                                                    }
                                                                                                } else if (codeObj != "mod") {
                                                                                                    if (codeObj != "mul") {
                                                                                                        if (codeObj != "ne") {
                                                                                                            if (codeObj != "neg") {
                                                                                                                if (codeObj == "not") {
                                                                                                                    if (stack.topIsInt()) {
                                                                                                                        stack.pushInt(stack.popInt() ^ (-1));
                                                                                                                        codePtr = codePtr2;
                                                                                                                    } else {
                                                                                                                        stack.pushBool(!stack.popBool());
                                                                                                                        codePtr = codePtr2;
                                                                                                                    }
                                                                                                                } else if (codeObj == "or") {
                                                                                                                    if (stack.topTwoAreInts()) {
                                                                                                                        int i13 = stack.popInt();
                                                                                                                        int i14 = stack.popInt();
                                                                                                                        stack.pushInt(i14 | i13);
                                                                                                                        codePtr = codePtr2;
                                                                                                                    } else {
                                                                                                                        boolean b5 = stack.popBool();
                                                                                                                        boolean b6 = stack.popBool();
                                                                                                                        stack.pushBool(b6 || b5);
                                                                                                                        codePtr = codePtr2;
                                                                                                                    }
                                                                                                                } else if (codeObj != "pop") {
                                                                                                                    if (codeObj != "roll") {
                                                                                                                        if (codeObj == "round") {
                                                                                                                            if (stack.topIsInt()) {
                                                                                                                                codePtr = codePtr2;
                                                                                                                            } else {
                                                                                                                                double r11 = stack.popNum();
                                                                                                                                stack.pushReal(r11 >= 0.0d ? Math.floor(0.5d + r11) : Math.ceil(r11 - 0.5d));
                                                                                                                                codePtr = codePtr2;
                                                                                                                            }
                                                                                                                        } else if (codeObj != "sin") {
                                                                                                                            if (codeObj != "sqrt") {
                                                                                                                                if (codeObj != "sub") {
                                                                                                                                    if (codeObj != "true") {
                                                                                                                                        if (codeObj == "truncate") {
                                                                                                                                            if (stack.topIsInt()) {
                                                                                                                                                codePtr = codePtr2;
                                                                                                                                            } else {
                                                                                                                                                double r12 = stack.popNum();
                                                                                                                                                stack.pushReal(r12 >= 0.0d ? Math.floor(r12) : Math.ceil(r12));
                                                                                                                                                codePtr = codePtr2;
                                                                                                                                            }
                                                                                                                                        } else if (codeObj != "xor") {
                                                                                                                                            if (codeObj != "if") {
                                                                                                                                                if (codeObj != "ifelse") {
                                                                                                                                                    break;
                                                                                                                                                }
                                                                                                                                                boolean b7 = stack.popBool();
                                                                                                                                                if (b7) {
                                                                                                                                                    exec(stack, codePtr2 + 2);
                                                                                                                                                } else {
                                                                                                                                                    exec(stack, ((Integer) this.code.elementAt(codePtr2)).intValue());
                                                                                                                                                }
                                                                                                                                                codePtr = ((Integer) this.code.elementAt(codePtr2 + 1)).intValue();
                                                                                                                                            } else {
                                                                                                                                                boolean b8 = stack.popBool();
                                                                                                                                                if (b8) {
                                                                                                                                                    exec(stack, codePtr2 + 2);
                                                                                                                                                }
                                                                                                                                                codePtr = ((Integer) this.code.elementAt(codePtr2 + 1)).intValue();
                                                                                                                                            }
                                                                                                                                        } else if (stack.topTwoAreInts()) {
                                                                                                                                            int i15 = stack.popInt();
                                                                                                                                            int i16 = stack.popInt();
                                                                                                                                            stack.pushInt(i16 ^ i15);
                                                                                                                                            codePtr = codePtr2;
                                                                                                                                        } else {
                                                                                                                                            boolean b9 = stack.popBool();
                                                                                                                                            boolean b10 = stack.popBool();
                                                                                                                                            stack.pushBool(b10 ^ b9);
                                                                                                                                            codePtr = codePtr2;
                                                                                                                                        }
                                                                                                                                    } else {
                                                                                                                                        stack.pushBool(true);
                                                                                                                                        codePtr = codePtr2;
                                                                                                                                    }
                                                                                                                                } else if (stack.topTwoAreInts()) {
                                                                                                                                    int i17 = stack.popInt();
                                                                                                                                    int i18 = stack.popInt();
                                                                                                                                    stack.pushInt(i18 - i17);
                                                                                                                                    codePtr = codePtr2;
                                                                                                                                } else {
                                                                                                                                    double r13 = stack.popNum();
                                                                                                                                    double r14 = stack.popNum();
                                                                                                                                    stack.pushReal(r14 - r13);
                                                                                                                                    codePtr = codePtr2;
                                                                                                                                }
                                                                                                                            } else {
                                                                                                                                stack.pushReal(Math.sqrt(stack.popNum()));
                                                                                                                                codePtr = codePtr2;
                                                                                                                            }
                                                                                                                        } else {
                                                                                                                            stack.pushReal(Math.sin(stack.popNum()));
                                                                                                                            codePtr = codePtr2;
                                                                                                                        }
                                                                                                                    } else {
                                                                                                                        int i19 = stack.popInt();
                                                                                                                        int i20 = stack.popInt();
                                                                                                                        stack.roll(i20, i19);
                                                                                                                        codePtr = codePtr2;
                                                                                                                    }
                                                                                                                } else {
                                                                                                                    stack.pop();
                                                                                                                    codePtr = codePtr2;
                                                                                                                }
                                                                                                            } else if (stack.topIsInt()) {
                                                                                                                stack.pushInt(-stack.popInt());
                                                                                                                codePtr = codePtr2;
                                                                                                            } else {
                                                                                                                stack.pushReal(-stack.popNum());
                                                                                                                codePtr = codePtr2;
                                                                                                            }
                                                                                                        } else if (stack.topTwoAreInts()) {
                                                                                                            int i21 = stack.popInt();
                                                                                                            int i22 = stack.popInt();
                                                                                                            stack.pushBool(i22 != i21);
                                                                                                            codePtr = codePtr2;
                                                                                                        } else if (stack.topTwoAreNums()) {
                                                                                                            double r15 = stack.popNum();
                                                                                                            double r16 = stack.popNum();
                                                                                                            stack.pushBool(r16 != r15);
                                                                                                            codePtr = codePtr2;
                                                                                                        } else {
                                                                                                            boolean b11 = stack.popBool();
                                                                                                            boolean b12 = stack.popBool();
                                                                                                            stack.pushBool(b12 ^ b11);
                                                                                                            codePtr = codePtr2;
                                                                                                        }
                                                                                                    } else if (stack.topTwoAreInts()) {
                                                                                                        int i23 = stack.popInt();
                                                                                                        int i24 = stack.popInt();
                                                                                                        stack.pushInt(i24 * i23);
                                                                                                        codePtr = codePtr2;
                                                                                                    } else {
                                                                                                        double r17 = stack.popNum();
                                                                                                        double r18 = stack.popNum();
                                                                                                        stack.pushReal(r18 * r17);
                                                                                                        codePtr = codePtr2;
                                                                                                    }
                                                                                                } else {
                                                                                                    int i25 = stack.popInt();
                                                                                                    int i26 = stack.popInt();
                                                                                                    stack.pushInt(i26 % i25);
                                                                                                    codePtr = codePtr2;
                                                                                                }
                                                                                            } else {
                                                                                                stack.pushReal(Math.log(stack.popNum()) / Math.log(10.0d));
                                                                                                codePtr = codePtr2;
                                                                                            }
                                                                                        } else {
                                                                                            stack.pushReal(Math.log(stack.popNum()));
                                                                                            codePtr = codePtr2;
                                                                                        }
                                                                                    } else {
                                                                                        stack.index(stack.popInt());
                                                                                        codePtr = codePtr2;
                                                                                    }
                                                                                } else {
                                                                                    int i27 = stack.popInt();
                                                                                    int i28 = stack.popInt();
                                                                                    stack.pushInt(i28 / i27);
                                                                                    codePtr = codePtr2;
                                                                                }
                                                                            } else if (stack.topIsInt()) {
                                                                                codePtr = codePtr2;
                                                                            } else {
                                                                                stack.pushReal(Math.floor(stack.popNum()));
                                                                                codePtr = codePtr2;
                                                                            }
                                                                        } else {
                                                                            stack.pushBool(false);
                                                                            codePtr = codePtr2;
                                                                        }
                                                                    } else {
                                                                        double r19 = stack.popNum();
                                                                        double r20 = stack.popNum();
                                                                        stack.pushReal(Math.pow(r20, r19));
                                                                        codePtr = codePtr2;
                                                                    }
                                                                } else {
                                                                    stack.roll(2, 1);
                                                                    codePtr = codePtr2;
                                                                }
                                                            } else {
                                                                stack.copy(1);
                                                                codePtr = codePtr2;
                                                            }
                                                        } else {
                                                            double r21 = stack.popNum();
                                                            double r22 = stack.popNum();
                                                            stack.pushReal(r22 / r21);
                                                            codePtr = codePtr2;
                                                        }
                                                    } else if (stack.topIsReal()) {
                                                        codePtr = codePtr2;
                                                    } else {
                                                        stack.pushReal(stack.popNum());
                                                        codePtr = codePtr2;
                                                    }
                                                } else if (stack.topIsInt()) {
                                                    codePtr = codePtr2;
                                                } else {
                                                    stack.pushInt((int) stack.popNum());
                                                    codePtr = codePtr2;
                                                }
                                            } else {
                                                stack.pushReal(Math.cos(stack.popNum()));
                                                codePtr = codePtr2;
                                            }
                                        } else {
                                            stack.copy(stack.popInt());
                                            codePtr = codePtr2;
                                        }
                                    } else if (stack.topIsInt()) {
                                        codePtr = codePtr2;
                                    } else {
                                        stack.pushReal(Math.ceil(stack.popNum()));
                                        codePtr = codePtr2;
                                    }
                                } else {
                                    int i29 = stack.popInt();
                                    int i30 = stack.popInt();
                                    if (i29 > 0) {
                                        stack.pushInt(i30 << i29);
                                        codePtr = codePtr2;
                                    } else if (i29 < 0) {
                                        stack.pushInt(i30 >>> i29);
                                        codePtr = codePtr2;
                                    } else {
                                        stack.pushInt(i30);
                                        codePtr = codePtr2;
                                    }
                                }
                            } else {
                                double r23 = stack.popNum();
                                double r24 = stack.popNum();
                                stack.pushReal(Math.atan2(r24, r23));
                                codePtr = codePtr2;
                            }
                        } else if (stack.topTwoAreInts()) {
                            int i31 = stack.popInt();
                            int i32 = stack.popInt();
                            stack.pushInt(i32 + i31);
                            codePtr = codePtr2;
                        } else {
                            double r25 = stack.popNum();
                            double r26 = stack.popNum();
                            stack.pushReal(r26 + r25);
                            codePtr = codePtr2;
                        }
                    } else if (stack.topIsInt()) {
                        stack.pushInt(Math.abs(stack.popInt()));
                        codePtr = codePtr2;
                    } else {
                        stack.pushReal(Math.abs(stack.popNum()));
                        codePtr = codePtr2;
                    }
                } else {
                    stack.pushReal(((Double) codeObj).doubleValue());
                    codePtr = codePtr2;
                }
            } else {
                stack.pushInt(((Integer) codeObj).intValue());
                codePtr = codePtr2;
            }
        }
        if (codeObj == "}") {
        } else {
            throw new InternalException("Bad object in PostScript function code");
        }
    }

    String getCodeString() {
        return this.codeString.toString();
    }

    @Override // com.cerience.reader.pdf.Function
    public Object clone() {
        PostScriptFunction newObj = new PostScriptFunction();
        super.clone(newObj);
        newObj.codeString = this.codeString;
        newObj.code = this.code;
        return newObj;
    }
}
