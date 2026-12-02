package com.cerience.reader.cpdf;

import com.google.common.primitives.UnsignedBytes;

/* JADX INFO: loaded from: classes.dex */
class GraphicsParser {
    private byte[] data;
    private int index;

    GraphicsParser(String string) {
        this.data = string.getBytes();
    }

    GraphicsCommand getNextCommand() {
        GraphicsCommand cmd = new GraphicsCommand();
        while (this.index < this.data.length) {
            int c = this.data[this.index];
            if (Character.isDigit(c)) {
                cmd.addOperand(parseDigits());
            } else if (Character.isWhitespace(c)) {
                this.index++;
            } else if (c == 47) {
                cmd.addOperand(parseChars());
            } else {
                cmd.setOperation(parseChars());
                break;
            }
        }
        if (cmd.getOperation() == null) {
            return null;
        }
        return cmd;
    }

    Number parseDigits() {
        int startIndex = this.index;
        boolean isFloat = false;
        int c = this.data[this.index] & UnsignedBytes.MAX_VALUE;
        while (Character.isDigit(c)) {
            this.index++;
            if (this.index == this.data.length) {
                break;
            }
            c = this.data[this.index] & UnsignedBytes.MAX_VALUE;
            if (c == 46) {
                isFloat = true;
                this.index++;
                if (this.index == this.data.length) {
                    break;
                }
                c = this.data[this.index] & UnsignedBytes.MAX_VALUE;
            }
        }
        if (isFloat) {
            return Float.valueOf(new String(this.data, startIndex, this.index - startIndex));
        }
        return Integer.valueOf(new String(this.data, startIndex, this.index - startIndex));
    }

    String parseChars() {
        int startIndex = this.index;
        byte b = this.data[this.index];
        while (!Character.isWhitespace(c)) {
            this.index++;
            if (this.index == this.data.length) {
                break;
            }
            b = this.data[this.index];
        }
        return new String(this.data, startIndex, this.index - startIndex);
    }
}
