package com.cerience.reader.cpdf;

import com.cerience.reader.app.Utils;
import com.cerience.reader.pdf.CharCodeToUnicode;
import com.cerience.reader.pdf.XRef;
import com.cerience.reader.render.FontObj;
import com.cerience.reader.render.RenderObj;
import com.cerience.reader.render.XYRect;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;
import java.util.Vector;
import java.util.zip.Deflater;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.time.DateUtils;
import org.apache.commons.p004io.IOUtils;

/* JADX INFO: loaded from: classes.dex */
public class PdfUtils {
    public static final float SCALE_DEV_TO_USER = 0.24f;
    public static final float SCALE_USER_TO_DEV = 4.1666665f;

    static String intToNumberStr(int value, int maxDecDigits, int scale) {
        String s = intToFloatStr(value, maxDecDigits, scale);
        if (s.endsWith(".0")) {
            return s.substring(0, s.indexOf(46));
        }
        return s;
    }

    static String intToFloatStr(int value, int maxDecDigits, int scale) {
        return value == scale ? "1.0" : fltToFloatStr(value / scale, maxDecDigits);
    }

    static String fltToNumberStr(float value, int maxDecimalDigits) {
        String s = fltToFloatStr(value, maxDecimalDigits);
        if (s.endsWith(".0")) {
            return s.substring(0, s.indexOf(46));
        }
        return s;
    }

    static String fltToFloatStr(float value, int maxDecimalDigits) {
        String s = Float.toString(value);
        int len = s.length();
        int decimalIndex = s.indexOf(46);
        int firstDigit = decimalIndex + 1;
        int stopIndex = Math.min(len, firstDigit + maxDecimalDigits);
        int zeroCount = 0;
        int i = firstDigit;
        while (true) {
            if (i < stopIndex) {
                i++;
                char c = s.charAt(i);
                if (c != '0') {
                    zeroCount = 0;
                } else {
                    zeroCount++;
                    if (zeroCount == 2) {
                        break;
                    }
                }
            } else {
                i = i;
                break;
            }
        }
        int endIndex = i - zeroCount;
        if (endIndex == firstDigit) {
            endIndex++;
        }
        return s.substring(0, endIndex);
    }

    static XYRect createClipBox(float x1, float y1, float x2, float y2, float pad) {
        XYRect bbox = new XYRect();
        if (x1 < x2) {
            bbox.f166x = (int) (x1 - pad);
            bbox.width = (int) ((x2 - x1) + 1.0f + 0.5f + (2.0f * pad));
        } else {
            bbox.f166x = (int) (x2 - pad);
            bbox.width = (int) ((x1 - x2) + 1.0f + 0.5f + (2.0f * pad));
        }
        if (y1 < y2) {
            bbox.f167y = (int) (y1 - pad);
            bbox.height = (int) ((y2 - y1) + 1.0f + 0.5f + (2.0f * pad));
        } else {
            bbox.f167y = (int) (y2 - pad);
            bbox.height = (int) ((y1 - y2) + 1.0f + 0.5f + (2.0f * pad));
        }
        return bbox;
    }

    static String formatColorOp(PdfColor color, boolean strokingOp) {
        StringBuffer sb = new StringBuffer();
        if (color.isGrayscale()) {
            sb.append(color.toGrayString());
            if (strokingOp) {
                sb.append(" G");
            } else {
                sb.append(" g");
            }
        } else {
            sb.append(color.toString());
            if (strokingOp) {
                sb.append(" RG");
            } else {
                sb.append(" rg");
            }
        }
        return sb.toString();
    }

    static String renderColorOp(PdfColor color, boolean strokingOp) {
        StringBuffer sb = new StringBuffer();
        if (color.isGrayscale()) {
            sb.append(color.toGrayString());
            if (strokingOp) {
                sb.append(" G");
            } else {
                sb.append(" g");
            }
        } else {
            sb.append(color.toString());
            if (strokingOp) {
                sb.append(" RG");
            } else {
                sb.append(" rg");
            }
        }
        return sb.toString();
    }

    public static String longToPdfDate(long date) {
        StringBuffer sb = new StringBuffer();
        try {
            Date sysDate = new Date(date);
            Calendar cal = Calendar.getInstance();
            cal.setTime(sysDate);
            SimpleDateFormat sdf = new SimpleDateFormat("'D:'yyyyMMddHHmmss");
            sb.append(sdf.format(sysDate));
            int offset = TimeZone.getDefault().getOffset(1, cal.get(1), cal.get(2), cal.get(5), cal.get(7), cal.get(14)) / DateUtils.MILLIS_IN_HOUR;
            if (offset == 0) {
                sb.append('Z');
            } else if (offset > 0) {
                sb.append('+');
            } else {
                sb.append('-');
            }
            int offset2 = Math.abs(offset);
            if (offset2 < 10) {
                sb.append('0');
            }
            sb.append(offset2);
            sb.append("'00'");
        } catch (Exception e) {
        }
        return sb.toString();
    }

    public static String[] getFieldValues(PdfField field) {
        String[] values = null;
        PdfField.FieldValue fv = field.getValue();
        if (fv != null) {
            if (fv.isArray()) {
                values = fv.getArray();
            } else {
                String value = null;
                if (fv.isName()) {
                    value = fv.getName().getName();
                } else if (fv.isString()) {
                    value = fv.getString();
                }
                if (value != null) {
                    values = new String[]{value};
                }
            }
            if (values != null) {
                Object[] options = field.getOptArray();
                Object[] optExports = field.getOptExport();
                if (options == null || optExports == null || optExports[0] == null) {
                    return values;
                }
                Vector<String> mappedValues = new Vector<>();
                for (String s : values) {
                    int index = 0;
                    for (Object obj : optExports) {
                        if (((String) obj).equals(s)) {
                            break;
                        }
                        index++;
                    }
                    if (index < optExports.length) {
                        mappedValues.addElement((String) options[index]);
                    }
                }
                return (String[]) mappedValues.toArray(new String[mappedValues.size()]);
            }
        }
        return null;
    }

    public static byte[] deflate(byte[] stream) throws Exception {
        Deflater deflater = new Deflater();
        deflater.setInput(stream);
        deflater.finish();
        ByteArrayOutputStream bos = new ByteArrayOutputStream(stream.length);
        byte[] buffer = new byte[1024];
        while (!deflater.finished()) {
            int bytesCompressed = deflater.deflate(buffer);
            bos.write(buffer, 0, bytesCompressed);
        }
        bos.close();
        return bos.toByteArray();
    }

    public static String decodeText(String text) {
        String s = text;
        if (s != null) {
            if (s.startsWith("þÿ")) {
                StringBuffer sb = new StringBuffer();
                for (int i = 2; i < s.length(); i += 2) {
                    sb.append((char) (((s.charAt(i) & 255) << 8) | (s.charAt(i + 1) & 255)));
                }
                s = sb.toString();
            }
            return Utils.replace(Utils.replace(s, IOUtils.LINE_SEPARATOR_WINDOWS, IOUtils.LINE_SEPARATOR_UNIX), "\r", IOUtils.LINE_SEPARATOR_UNIX);
        }
        return s;
    }

    public static void writeEncodedText(String text, FontObj fontObj, XRef xref, int objNum, int objGen, DataOutputStream dos) {
        String encoded = encodeText(text, fontObj, false);
        String encodedText = encoded.substring(1, encoded.length() - 1);
        try {
            byte[] cryptData = xref.encodeText(encodedText, objNum, objGen);
            dos.writeBytes("(");
            dos.write(cryptData);
            dos.writeBytes(")");
        } catch (IOException e) {
            try {
                dos.writeBytes(encoded);
            } catch (Exception e2) {
            }
        }
    }

    public static String encodeText(String text, FontObj fontObj, boolean includeBOM) {
        StringBuffer sb = new StringBuffer();
        try {
            char[] src = fontObj == null ? text.toCharArray() : unicodeToCharCode(text, fontObj, false);
            boolean hexFormat = false;
            if (fontObj == null || fontObj.gfxFont == null || !fontObj.gfxFont.isCIDFont()) {
                for (char c : src) {
                    if ((65280 & c) != 0) {
                        hexFormat = true;
                        break;
                    }
                }
            } else {
                hexFormat = true;
            }
            if (hexFormat) {
                char[] src2 = text.toCharArray();
                sb.append('<');
                if (includeBOM) {
                    sb.append("FEFF");
                }
                for (char c2 : src2) {
                    if (c2 != '\n') {
                        int c3 = (c2 >> '\f') & 15;
                        sb.append((char) (c3 + (c3 <= 9 ? 48 : 55)));
                        int c4 = (c2 >> '\b') & 15;
                        sb.append((char) (c4 + (c4 <= 9 ? 48 : 55)));
                        int c5 = (c2 >> 4) & 15;
                        sb.append((char) (c5 + (c5 <= 9 ? 48 : 55)));
                        int c6 = c2 & 15;
                        sb.append((char) (c6 + (c6 <= 9 ? 48 : 55)));
                    }
                }
                sb.append('>');
            } else {
                sb.append('(');
                for (char c7 : src) {
                    int value = c7 & 255;
                    if (value > 127 || value == 40 || value == 41 || value == 92) {
                        sb.append(IOUtils.DIR_SEPARATOR_WINDOWS);
                        sb.append((char) (((value >> 6) & 7) + 48));
                        sb.append((char) (((value >> 3) & 7) + 48));
                        sb.append((char) ((value & 7) + 48));
                    } else if (value == 10) {
                        if (fontObj == null) {
                            sb.append("\\r");
                        } else {
                            sb.append(RenderObj.RO_LINECAPSQUARE);
                        }
                    } else {
                        sb.append((char) value);
                    }
                }
                sb.append(')');
            }
            return sb.toString();
        } catch (Exception e) {
            String out = Utils.replace(text, "(", "\\050");
            return Utils.replace(Utils.replace(out, ")", "\\051"), IOUtils.LINE_SEPARATOR_UNIX, "\\r");
        }
    }

    public static String encodeName(String text) {
        StringBuffer sb = new StringBuffer();
        try {
            char[] src = text.toCharArray();
            for (char c : src) {
                if (c == '#' || c == '/' || c == '\t' || c == ' ' || c == '\r' || c == '\n' || (c < '!' && c > '~')) {
                    sb.append('#');
                    sb.append(Integer.toHexString(c));
                } else {
                    sb.append(c);
                }
            }
            text = sb.toString();
            return text;
        } catch (Exception e) {
            return text;
        }
    }

    public static char[] unicodeToCharCode(String text, FontObj fontObj, boolean zeroForNonmapped) {
        char[] mappedChars = text.toCharArray();
        int length = text.length();
        CharCodeToUnicode ctu = fontObj.gfxFont.getToUnicode();
        for (int i = 0; i < length; i++) {
            if (mappedChars[i] > 255) {
                int ch = ctu.mapToCharCode(mappedChars[i]);
                if (ch != 0 || zeroForNonmapped) {
                    mappedChars[i] = (char) ch;
                } else {
                    mappedChars[i] = 164;
                }
            }
        }
        return mappedChars;
    }

    public static class Separator {
        boolean first = true;

        /* JADX INFO: renamed from: s */
        private final String f25s;

        public Separator(char c) {
            this.f25s = new StringBuilder().append(c).toString();
        }

        public Separator(String s) {
            this.f25s = s;
        }

        public String toString() {
            if (!this.first) {
                return this.f25s;
            }
            this.first = false;
            return StringUtils.EMPTY;
        }

        public static <T> boolean isEmpty(Iterable<T> items) {
            return !items.iterator().hasNext();
        }

        public static <T> String wrap(String wrap, Iterable<T> items, String between) {
            return wrap(wrap, wrap, items, between);
        }

        public static <T> String wrap(String begin, String end, Iterable<T> items, String between) {
            if (isEmpty(items)) {
                return StringUtils.EMPTY;
            }
            String $ = begin;
            Separator s = new Separator(between);
            for (T t : items) {
                $ = String.valueOf($) + s + t.toString();
            }
            return String.valueOf($) + end;
        }

        public static <T> String wrap(String begin, String end, T[] tArr, String between) {
            if (tArr.length == 0) {
                return StringUtils.EMPTY;
            }
            String $ = begin;
            Separator s = new Separator(between);
            for (T t : tArr) {
                $ = String.valueOf($) + s + t.toString();
            }
            return String.valueOf($) + end;
        }
    }
}
