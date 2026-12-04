package com.cerience.reader.blocker;

import java.util.Vector;

/* JADX INFO: loaded from: classes.dex */
public class ReflowBlockObj {
    public int backgroundColor;
    public int type;
    public int xBegin;
    public int xEnd;
    public int yBegin;
    public int yEnd;
    public Vector<Object> objs = new Vector<>(15, 10);
    public int scaleNumerator = 1;
    public int scaleDenominator = 1;
    public int translateX = 0;
    public int translateY = 0;

    public ReflowBlockObj(int backgroundColorA, int typeA) {
        this.backgroundColor = backgroundColorA;
        this.type = typeA;
    }

    public void AddReflowTextLine(ReflowTextLineObj reflowTextLineObj) {
        if (this.objs.isEmpty()) {
            this.xBegin = reflowTextLineObj.xBegin;
            this.yBegin = reflowTextLineObj.yBegin;
            this.xEnd = reflowTextLineObj.xEnd;
            this.yEnd = reflowTextLineObj.yEnd;
        } else {
            this.xBegin = Math.min(this.xBegin, reflowTextLineObj.xBegin);
            this.yBegin = Math.min(this.yBegin, reflowTextLineObj.yBegin);
            this.xEnd = Math.max(this.xEnd, reflowTextLineObj.xEnd);
            this.yEnd = Math.max(this.yEnd, reflowTextLineObj.yEnd);
        }
        this.objs.addElement(reflowTextLineObj);
    }

    public void AddTextLine(TextLineObj textLine) {
        for (WordObj word = textLine.firstWord; word != null; word = word.nextWord) {
            for (CharObj ch = word.firstChar; ch != null; ch = ch.nextChar) {
                int den = Math.max(1, this.scaleDenominator);
                ch.reflowXBegin = ((ch.xBegin * this.scaleNumerator) / den) + this.translateX;
                ch.reflowYBegin = ((ch.yBegin * this.scaleNumerator) / den) + this.translateY;
                ch.reflowXEnd = ((ch.xEnd * this.scaleNumerator) / den) + this.translateX;
                ch.reflowYEnd = ((ch.yEnd * this.scaleNumerator) / den) + this.translateY;
            }
        }
        if (this.type != 3) {
            this.objs.addElement(textLine);
            return;
        }
        if (textLine.firstWord == null || getTableCellBounds(textLine.firstWord) == null) {
            this.objs.addElement(textLine);
            return;
        }
        for (WordObj word = textLine.firstWord; word != null; word = word.nextWord) {
            int[] cell = getTableCellBounds(word);
            if (cell == null) continue;
            int left = cell[0] + 10;
            int right = cell[2] - 10;
            int startX = Math.max(word.xBegin, left);
            int[] end = addTableWord(word, left, right, startX, word.baseline);
            int scaledEnd = ((end[1] + 1) * this.scaleNumerator) / Math.max(1, this.scaleDenominator) + this.translateY;
            if (scaledEnd > this.yEnd) this.yEnd = scaledEnd;
        }
    }

    private int[] getTableCellBounds(WordObj word) {
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE, maxY = Integer.MIN_VALUE;
        boolean found = false;
        for (Object obj : this.objs) {
            if (!(obj instanceof PathColl)) continue;
            PathColl path = (PathColl) obj;
            minX = Math.min(minX, path.xBegin);
            minY = Math.min(minY, path.yBegin);
            maxX = Math.max(maxX, path.xEnd);
            maxY = Math.max(maxY, path.yEnd);
            found = true;
        }
        if (!found) return null;
        int cx = (word.xBegin + word.xEnd) / 2;
        int cy = (word.yBegin + word.yEnd) / 2;
        int left = minX, top = minY, right = maxX, bottom = maxY;
        for (Object obj : this.objs) {
            if (!(obj instanceof PathColl)) continue;
            PathColl path = (PathColl) obj;
            if (path.bVertLine && path.yBegin <= cy && path.yEnd >= cy) {
                int x = (path.xBegin + path.xEnd) / 2;
                if (x <= cx && x > left) left = x;
                else if (x > cx && x < right) right = x;
            }
            if (path.bHorLine && path.xBegin <= cx && path.xEnd >= cx) {
                int y = (path.yBegin + path.yEnd) / 2;
                if (y <= cy && y > top) top = y;
                else if (y > cy && y < bottom) bottom = y;
            }
        }
        return new int[] { left, top, right, bottom };
    }

    private int[] addTableWord(WordObj word, int cellLeft, int cellRight, int startX, int baseline) {
        int x = startX;
        int y = baseline;
        ReflowTextLineObj line = new ReflowTextLineObj();
        com.cerience.reader.render.TextObj textObj = null;
        com.cerience.reader.render.FontObj activeFont = null;
        for (CharObj ch = word.firstChar; ch != null; ch = ch.nextChar) {
            int fontSize = ch.fontSize > 0 ? ch.fontSize : Math.max(1, word.fontSize);
            int width = ch.xEnd - ch.xBegin;
            if (width <= 0) width = Math.max(1, fontSize / 2);
            if (x + width > cellRight - 10 && x > cellLeft + 10) {
                if (textObj != null) {
                    textObj.finish(x, y);
                    line.AddTextObj(textObj);
                    textObj = null;
                }
                x = cellLeft + 10;
                y += fontSize + 4;
            }
            com.cerience.reader.render.FontObj font = ch.textObj.fontObj;
            if (textObj == null || font != activeFont) {
                if (textObj != null) {
                    textObj.finish(x, y);
                    line.AddTextObj(textObj);
                }
                com.cerience.reader.render.XYRect bbox =
                    new com.cerience.reader.render.XYRect(x, y - fontSize - 2, fontSize, fontSize + 4);
                textObj = new com.cerience.reader.render.TextObj(bbox, font);
                activeFont = font;
            }
            textObj.addChar(ch.unicodeValue, ch.glyphValue, x, y);
            x += width;
        }
        if (textObj != null) {
            textObj.finish(x, y);
            line.AddTextObj(textObj);
        }
        this.objs.addElement(line);
        return new int[] { x, y };
    }

    public void AddPathColl(PathColl pathColl) {
        this.objs.addElement(pathColl);
    }

    public void AddImageColl(ImageColl imageColl) {
        this.objs.addElement(imageColl);
    }
}
