package com.cerience.reader.pdf;

import android.support.v4.app.FragmentTransaction;
import android.support.v4.internal.view.SupportMenu;
import android.support.v4.media.TransportMediator;
import android.support.v4.view.MotionEventCompat;
import com.dropbox.client2.exception.DropboxServerException;
import com.google.android.gms.location.LocationRequest;
import com.google.api.client.http.HttpStatusCodes;
import com.google.common.primitives.UnsignedBytes;
import java.util.Arrays;

/* JADX INFO: loaded from: classes.dex */
public class FlateStream extends FilterStream {
    private static final int maxCodeLenCodes = 19;
    private static final int maxLitCodes = 288;
    private static final int windowMask = 32767;
    private static final int windowSize = 32768;
    private int blockLen;
    private byte[] buf;
    private int codeBuf;
    private int[] codeLengths;
    private int codeSize;
    private boolean compressedBlock;
    private HuffmanTab distCodeTab;
    private boolean endOfBlock;
    private boolean eof;
    private int index;
    private HuffmanTab litCodeTab;
    StreamPredictor pred;
    private int remain;
    private static final int[] codeLenCodeMap = {16, 17, 18, 0, 8, 7, 9, 6, 10, 5, 11, 4, 12, 3, 13, 2, 14, 1, 15};
    private static final Decode[] lengthDecode = {new Decode(0, 3), new Decode(0, 4), new Decode(0, 5), new Decode(0, 6), new Decode(0, 7), new Decode(0, 8), new Decode(0, 9), new Decode(0, 10), new Decode(1, 11), new Decode(1, 13), new Decode(1, 15), new Decode(1, 17), new Decode(2, 19), new Decode(2, 23), new Decode(2, 27), new Decode(2, 31), new Decode(3, 35), new Decode(3, 43), new Decode(3, 51), new Decode(3, 59), new Decode(4, 67), new Decode(4, 83), new Decode(4, 99), new Decode(4, 115), new Decode(5, 131), new Decode(5, 163), new Decode(5, 195), new Decode(5, 227), new Decode(0, 258), new Decode(0, 258), new Decode(0, 258)};
    private static final Decode[] distDecode = {new Decode(0, 1), new Decode(0, 2), new Decode(0, 3), new Decode(0, 4), new Decode(1, 5), new Decode(1, 7), new Decode(2, 9), new Decode(2, 13), new Decode(3, 17), new Decode(3, 25), new Decode(4, 33), new Decode(4, 49), new Decode(5, 65), new Decode(5, 97), new Decode(6, 129), new Decode(6, 193), new Decode(7, 257), new Decode(7, 385), new Decode(8, 513), new Decode(8, 769), new Decode(9, 1025), new Decode(9, 1537), new Decode(10, 2049), new Decode(10, 3073), new Decode(11, FragmentTransaction.TRANSIT_FRAGMENT_OPEN), new Decode(11, 6145), new Decode(12, 8193), new Decode(12, 12289), new Decode(13, 16385), new Decode(13, 24577)};
    private static final int maxDistCodes = 30;
    private static final int[][] fixedLitCodeTabCodes = {new int[]{7, 256}, new int[]{8, 80}, new int[]{8, 16}, new int[]{8, 280}, new int[]{7, 272}, new int[]{8, 112}, new int[]{8, 48}, new int[]{9, 192}, new int[]{7, 264}, new int[]{8, 96}, new int[]{8, 32}, new int[]{9, 160}, new int[]{8, 0}, new int[]{8, 128}, new int[]{8, 64}, new int[]{9, 224}, new int[]{7, 260}, new int[]{8, 88}, new int[]{8, 24}, new int[]{9, 144}, new int[]{7, 276}, new int[]{8, 120}, new int[]{8, 56}, new int[]{9, 208}, new int[]{7, 268}, new int[]{8, 104}, new int[]{8, 40}, new int[]{9, 176}, new int[]{8, 8}, new int[]{8, 136}, new int[]{8, 72}, new int[]{9, 240}, new int[]{7, 258}, new int[]{8, 84}, new int[]{8, 20}, new int[]{8, 284}, new int[]{7, 274}, new int[]{8, 116}, new int[]{8, 52}, new int[]{9, 200}, new int[]{7, 266}, new int[]{8, 100}, new int[]{8, 36}, new int[]{9, 168}, new int[]{8, 4}, new int[]{8, 132}, new int[]{8, 68}, new int[]{9, 232}, new int[]{7, 262}, new int[]{8, 92}, new int[]{8, 28}, new int[]{9, 152}, new int[]{7, 278}, new int[]{8, 124}, new int[]{8, 60}, new int[]{9, 216}, new int[]{7, 270}, new int[]{8, 108}, new int[]{8, 44}, new int[]{9, 184}, new int[]{8, 12}, new int[]{8, 140}, new int[]{8, 76}, new int[]{9, 248}, new int[]{7, 257}, new int[]{8, 82}, new int[]{8, 18}, new int[]{8, 282}, new int[]{7, 273}, new int[]{8, 114}, new int[]{8, 50}, new int[]{9, 196}, new int[]{7, 265}, new int[]{8, 98}, new int[]{8, 34}, new int[]{9, 164}, new int[]{8, 2}, new int[]{8, TransportMediator.KEYCODE_MEDIA_RECORD}, new int[]{8, 66}, new int[]{9, 228}, new int[]{7, 261}, new int[]{8, 90}, new int[]{8, 26}, new int[]{9, 148}, new int[]{7, 277}, new int[]{8, 122}, new int[]{8, 58}, new int[]{9, 212}, new int[]{7, 269}, new int[]{8, 106}, new int[]{8, 42}, new int[]{9, 180}, new int[]{8, 10}, new int[]{8, 138}, new int[]{8, 74}, new int[]{9, 244}, new int[]{7, 259}, new int[]{8, 86}, new int[]{8, 22}, new int[]{8, 286}, new int[]{7, 275}, new int[]{8, 118}, new int[]{8, 54}, new int[]{9, HttpStatusCodes.STATUS_CODE_NO_CONTENT}, new int[]{7, 267}, new int[]{8, LocationRequest.PRIORITY_BALANCED_POWER_ACCURACY}, new int[]{8, 38}, new int[]{9, 172}, new int[]{8, 6}, new int[]{8, 134}, new int[]{8, 70}, new int[]{9, 236}, new int[]{7, 263}, new int[]{8, 94}, new int[]{8, maxDistCodes}, new int[]{9, 156}, new int[]{7, 279}, new int[]{8, TransportMediator.KEYCODE_MEDIA_PLAY}, new int[]{8, 62}, new int[]{9, 220}, new int[]{7, 271}, new int[]{8, 110}, new int[]{8, 46}, new int[]{9, 188}, new int[]{8, 14}, new int[]{8, 142}, new int[]{8, 78}, new int[]{9, 252}, new int[]{7, 256}, new int[]{8, 81}, new int[]{8, 17}, new int[]{8, 281}, new int[]{7, 272}, new int[]{8, 113}, new int[]{8, 49}, new int[]{9, 194}, new int[]{7, 264}, new int[]{8, 97}, new int[]{8, 33}, new int[]{9, 162}, new int[]{8, 1}, new int[]{8, 129}, new int[]{8, 65}, new int[]{9, 226}, new int[]{7, 260}, new int[]{8, 89}, new int[]{8, 25}, new int[]{9, 146}, new int[]{7, 276}, new int[]{8, 121}, new int[]{8, 57}, new int[]{9, 210}, new int[]{7, 268}, new int[]{8, LocationRequest.PRIORITY_NO_POWER}, new int[]{8, 41}, new int[]{9, 178}, new int[]{8, 9}, new int[]{8, 137}, new int[]{8, 73}, new int[]{9, 242}, new int[]{7, 258}, new int[]{8, 85}, new int[]{8, 21}, new int[]{8, 285}, new int[]{7, 274}, new int[]{8, 117}, new int[]{8, 53}, new int[]{9, 202}, new int[]{7, 266}, new int[]{8, 101}, new int[]{8, 37}, new int[]{9, 170}, new int[]{8, 5}, new int[]{8, 133}, new int[]{8, 69}, new int[]{9, 234}, new int[]{7, 262}, new int[]{8, 93}, new int[]{8, 29}, new int[]{9, 154}, new int[]{7, 278}, new int[]{8, 125}, new int[]{8, 61}, new int[]{9, 218}, new int[]{7, 270}, new int[]{8, 109}, new int[]{8, 45}, new int[]{9, 186}, new int[]{8, 13}, new int[]{8, 141}, new int[]{8, 77}, new int[]{9, 250}, new int[]{7, 257}, new int[]{8, 83}, new int[]{8, 19}, new int[]{8, 283}, new int[]{7, 273}, new int[]{8, 115}, new int[]{8, 51}, new int[]{9, 198}, new int[]{7, 265}, new int[]{8, 99}, new int[]{8, 35}, new int[]{9, 166}, new int[]{8, 3}, new int[]{8, 131}, new int[]{8, 67}, new int[]{9, 230}, new int[]{7, 261}, new int[]{8, 91}, new int[]{8, 27}, new int[]{9, 150}, new int[]{7, 277}, new int[]{8, 123}, new int[]{8, 59}, new int[]{9, 214}, new int[]{7, 269}, new int[]{8, 107}, new int[]{8, 43}, new int[]{9, 182}, new int[]{8, 11}, new int[]{8, 139}, new int[]{8, 75}, new int[]{9, 246}, new int[]{7, 259}, new int[]{8, 87}, new int[]{8, 23}, new int[]{8, 287}, new int[]{7, 275}, new int[]{8, 119}, new int[]{8, 55}, new int[]{9, DropboxServerException._206_PARTIAL_CONTENT}, new int[]{7, 267}, new int[]{8, 103}, new int[]{8, 39}, new int[]{9, 174}, new int[]{8, 7}, new int[]{8, 135}, new int[]{8, 71}, new int[]{9, 238}, new int[]{7, 263}, new int[]{8, 95}, new int[]{8, 31}, new int[]{9, 158}, new int[]{7, 279}, new int[]{8, TransportMediator.KEYCODE_MEDIA_PAUSE}, new int[]{8, 63}, new int[]{9, 222}, new int[]{7, 271}, new int[]{8, 111}, new int[]{8, 47}, new int[]{9, 190}, new int[]{8, 15}, new int[]{8, 143}, new int[]{8, 79}, new int[]{9, 254}, new int[]{7, 256}, new int[]{8, 80}, new int[]{8, 16}, new int[]{8, 280}, new int[]{7, 272}, new int[]{8, 112}, new int[]{8, 48}, new int[]{9, 193}, new int[]{7, 264}, new int[]{8, 96}, new int[]{8, 32}, new int[]{9, 161}, new int[]{8, 0}, new int[]{8, 128}, new int[]{8, 64}, new int[]{9, 225}, new int[]{7, 260}, new int[]{8, 88}, new int[]{8, 24}, new int[]{9, 145}, new int[]{7, 276}, new int[]{8, 120}, new int[]{8, 56}, new int[]{9, 209}, new int[]{7, 268}, new int[]{8, 104}, new int[]{8, 40}, new int[]{9, 177}, new int[]{8, 8}, new int[]{8, 136}, new int[]{8, 72}, new int[]{9, 241}, new int[]{7, 258}, new int[]{8, 84}, new int[]{8, 20}, new int[]{8, 284}, new int[]{7, 274}, new int[]{8, 116}, new int[]{8, 52}, new int[]{9, 201}, new int[]{7, 266}, new int[]{8, 100}, new int[]{8, 36}, new int[]{9, 169}, new int[]{8, 4}, new int[]{8, 132}, new int[]{8, 68}, new int[]{9, 233}, new int[]{7, 262}, new int[]{8, 92}, new int[]{8, 28}, new int[]{9, 153}, new int[]{7, 278}, new int[]{8, 124}, new int[]{8, 60}, new int[]{9, 217}, new int[]{7, 270}, new int[]{8, 108}, new int[]{8, 44}, new int[]{9, 185}, new int[]{8, 12}, new int[]{8, 140}, new int[]{8, 76}, new int[]{9, 249}, new int[]{7, 257}, new int[]{8, 82}, new int[]{8, 18}, new int[]{8, 282}, new int[]{7, 273}, new int[]{8, 114}, new int[]{8, 50}, new int[]{9, 197}, new int[]{7, 265}, new int[]{8, 98}, new int[]{8, 34}, new int[]{9, 165}, new int[]{8, 2}, new int[]{8, TransportMediator.KEYCODE_MEDIA_RECORD}, new int[]{8, 66}, new int[]{9, 229}, new int[]{7, 261}, new int[]{8, 90}, new int[]{8, 26}, new int[]{9, 149}, new int[]{7, 277}, new int[]{8, 122}, new int[]{8, 58}, new int[]{9, 213}, new int[]{7, 269}, new int[]{8, 106}, new int[]{8, 42}, new int[]{9, 181}, new int[]{8, 10}, new int[]{8, 138}, new int[]{8, 74}, new int[]{9, 245}, new int[]{7, 259}, new int[]{8, 86}, new int[]{8, 22}, new int[]{8, 286}, new int[]{7, 275}, new int[]{8, 118}, new int[]{8, 54}, new int[]{9, 205}, new int[]{7, 267}, new int[]{8, LocationRequest.PRIORITY_BALANCED_POWER_ACCURACY}, new int[]{8, 38}, new int[]{9, 173}, new int[]{8, 6}, new int[]{8, 134}, new int[]{8, 70}, new int[]{9, 237}, new int[]{7, 263}, new int[]{8, 94}, new int[]{8, maxDistCodes}, new int[]{9, 157}, new int[]{7, 279}, new int[]{8, TransportMediator.KEYCODE_MEDIA_PLAY}, new int[]{8, 62}, new int[]{9, 221}, new int[]{7, 271}, new int[]{8, 110}, new int[]{8, 46}, new int[]{9, 189}, new int[]{8, 14}, new int[]{8, 142}, new int[]{8, 78}, new int[]{9, 253}, new int[]{7, 256}, new int[]{8, 81}, new int[]{8, 17}, new int[]{8, 281}, new int[]{7, 272}, new int[]{8, 113}, new int[]{8, 49}, new int[]{9, 195}, new int[]{7, 264}, new int[]{8, 97}, new int[]{8, 33}, new int[]{9, 163}, new int[]{8, 1}, new int[]{8, 129}, new int[]{8, 65}, new int[]{9, 227}, new int[]{7, 260}, new int[]{8, 89}, new int[]{8, 25}, new int[]{9, 147}, new int[]{7, 276}, new int[]{8, 121}, new int[]{8, 57}, new int[]{9, 211}, new int[]{7, 268}, new int[]{8, LocationRequest.PRIORITY_NO_POWER}, new int[]{8, 41}, new int[]{9, 179}, new int[]{8, 9}, new int[]{8, 137}, new int[]{8, 73}, new int[]{9, 243}, new int[]{7, 258}, new int[]{8, 85}, new int[]{8, 21}, new int[]{8, 285}, new int[]{7, 274}, new int[]{8, 117}, new int[]{8, 53}, new int[]{9, 203}, new int[]{7, 266}, new int[]{8, 101}, new int[]{8, 37}, new int[]{9, 171}, new int[]{8, 5}, new int[]{8, 133}, new int[]{8, 69}, new int[]{9, 235}, new int[]{7, 262}, new int[]{8, 93}, new int[]{8, 29}, new int[]{9, 155}, new int[]{7, 278}, new int[]{8, 125}, new int[]{8, 61}, new int[]{9, 219}, new int[]{7, 270}, new int[]{8, 109}, new int[]{8, 45}, new int[]{9, 187}, new int[]{8, 13}, new int[]{8, 141}, new int[]{8, 77}, new int[]{9, 251}, new int[]{7, 257}, new int[]{8, 83}, new int[]{8, 19}, new int[]{8, 283}, new int[]{7, 273}, new int[]{8, 115}, new int[]{8, 51}, new int[]{9, 199}, new int[]{7, 265}, new int[]{8, 99}, new int[]{8, 35}, new int[]{9, 167}, new int[]{8, 3}, new int[]{8, 131}, new int[]{8, 67}, new int[]{9, 231}, new int[]{7, 261}, new int[]{8, 91}, new int[]{8, 27}, new int[]{9, 151}, new int[]{7, 277}, new int[]{8, 123}, new int[]{8, 59}, new int[]{9, 215}, new int[]{7, 269}, new int[]{8, 107}, new int[]{8, 43}, new int[]{9, 183}, new int[]{8, 11}, new int[]{8, 139}, new int[]{8, 75}, new int[]{9, 247}, new int[]{7, 259}, new int[]{8, 87}, new int[]{8, 23}, new int[]{8, 287}, new int[]{7, 275}, new int[]{8, 119}, new int[]{8, 55}, new int[]{9, 207}, new int[]{7, 267}, new int[]{8, 103}, new int[]{8, 39}, new int[]{9, 175}, new int[]{8, 7}, new int[]{8, 135}, new int[]{8, 71}, new int[]{9, 239}, new int[]{7, 263}, new int[]{8, 95}, new int[]{8, 31}, new int[]{9, 159}, new int[]{7, 279}, new int[]{8, TransportMediator.KEYCODE_MEDIA_PAUSE}, new int[]{8, 63}, new int[]{9, 223}, new int[]{7, 271}, new int[]{8, 111}, new int[]{8, 47}, new int[]{9, 191}, new int[]{8, 15}, new int[]{8, 143}, new int[]{8, 79}, new int[]{9, MotionEventCompat.ACTION_MASK}};
    private static final HuffmanTab fixedLitCodeTab = new HuffmanTab(fixedLitCodeTabCodes, 9);
    private static final int[][] fixedDistCodeTabCodes = {new int[]{5, 0}, new int[]{5, 16}, new int[]{5, 8}, new int[]{5, 24}, new int[]{5, 4}, new int[]{5, 20}, new int[]{5, 12}, new int[]{5, 28}, new int[]{5, 2}, new int[]{5, 18}, new int[]{5, 10}, new int[]{5, 26}, new int[]{5, 6}, new int[]{5, 22}, new int[]{5, 14}, new int[2], new int[]{5, 1}, new int[]{5, 17}, new int[]{5, 9}, new int[]{5, 25}, new int[]{5, 5}, new int[]{5, 21}, new int[]{5, 13}, new int[]{5, 29}, new int[]{5, 3}, new int[]{5, 19}, new int[]{5, 11}, new int[]{5, 27}, new int[]{5, 7}, new int[]{5, 23}, new int[]{5, 15}, new int[2]};
    private static final HuffmanTab fixedDistCodeTab = new HuffmanTab(fixedDistCodeTabCodes, 5);

    @Override // com.cerience.reader.pdf.FilterStream, com.cerience.reader.pdf.PDFStream
    public /* bridge */ /* synthetic */ PDFDict getDict() {
        return super.getDict();
    }

    @Override // com.cerience.reader.pdf.FilterStream, com.cerience.reader.pdf.PDFStream
    public /* bridge */ /* synthetic */ PDFStream getNextStream() {
        return super.getNextStream();
    }

    private static class HuffmanTab {
        int[] len;
        int maxLen;
        int maxLenMask;
        int[] val;

        HuffmanTab() {
            this.len = null;
            this.val = null;
            this.maxLen = 0;
            this.maxLenMask = 0;
        }

        HuffmanTab(int[][] tab, int maxLenA) {
            this.len = new int[tab.length];
            this.val = new int[tab.length];
            for (int i = 0; i < tab.length; i++) {
                this.len[i] = tab[i][0];
                this.val[i] = tab[i][1];
            }
            this.maxLen = maxLenA;
            this.maxLenMask = (1 << this.maxLen) - 1;
        }
    }

    private static class Decode {
        int bits;
        int first;

        Decode(int bits, int first) {
            this.bits = bits;
            this.first = first;
        }
    }

    FlateStream(PDFStream strA, int predictor, int columns, int colors, int bits) {
        super(strA);
        if (predictor != 1) {
            this.pred = new StreamPredictor(this, predictor, columns, colors, bits);
            if (!this.pred.isOk()) {
                this.pred = null;
                return;
            }
            return;
        }
        this.pred = null;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    public void reset() {
        this.buf = new byte[32768];
        this.codeLengths = new int[318];
        this.litCodeTab = new HuffmanTab();
        this.distCodeTab = new HuffmanTab();
        this.index = 0;
        this.remain = 0;
        this.codeBuf = 0;
        this.codeSize = 0;
        this.compressedBlock = false;
        this.endOfBlock = true;
        this.eof = true;
        this.str.reset();
        int cmf = this.str.getChar();
        int flg = this.str.getChar();
        if (cmf != -1 && flg != -1) {
            if ((cmf & 15) != 8) {
                PDFError.error(getPos(), "Unknown compression method in flate stream");
                return;
            }
            if (((cmf << 8) + flg) % 31 != 0) {
                PDFError.error(getPos(), "Bad FCHECK in flate stream");
            } else if ((flg & 32) != 0) {
                PDFError.error(getPos(), "FDICT bit set in flate stream");
            } else {
                this.eof = false;
            }
        }
    }

    @Override // com.cerience.reader.pdf.FilterStream, com.cerience.reader.pdf.PDFStream
    public void close() {
        super.close();
        this.buf = null;
        this.codeLengths = null;
        this.litCodeTab = null;
        this.distCodeTab = null;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    int getChar() {
        if (this.pred != null) {
            return this.pred.getChar();
        }
        while (this.remain == 0) {
            if (this.endOfBlock && this.eof) {
                return -1;
            }
            readSome();
        }
        int i = this.buf[this.index] & UnsignedBytes.MAX_VALUE;
        this.index = (this.index + 1) & windowMask;
        this.remain--;
        return i;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    int lookChar() {
        if (this.pred != null) {
            return this.pred.lookChar();
        }
        while (this.remain == 0) {
            if (this.endOfBlock && this.eof) {
                return -1;
            }
            readSome();
        }
        return this.buf[this.index] & UnsignedBytes.MAX_VALUE;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    int getRawChar() {
        while (this.remain == 0) {
            if (this.endOfBlock && this.eof) {
                return -1;
            }
            readSome();
        }
        int c = this.buf[this.index] & UnsignedBytes.MAX_VALUE;
        this.index = (this.index + 1) & windowMask;
        this.remain--;
        return c;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    public int read(byte[] outBuf, int offset, int outLen) {
        int len;
        int count = 0;
        while (count < outLen) {
            while (this.remain == 0) {
                if (this.endOfBlock && this.eof) {
                    if (count == 0) {
                        return -1;
                    }
                    return count;
                }
                if (this.endOfBlock && !startBlock()) {
                    return -1;
                }
                if (this.compressedBlock) {
                    int code1 = getHuffmanCodeWord(this.litCodeTab);
                    if (code1 < 0) {
                        PDFError.error(getPos(), "Unexpected end of file in flate stream");
                        this.eof = true;
                        this.endOfBlock = true;
                        this.remain = 0;
                        return -1;
                    }
                    if (code1 < 256) {
                        this.buf[this.index] = (byte) code1;
                        this.remain = 1;
                    } else if (code1 == 256) {
                        this.endOfBlock = true;
                        this.remain = 0;
                    } else {
                        int code2 = code1 - 257;
                        int code3 = lengthDecode[code2].bits;
                        if (code3 > 0 && (code3 = getCodeWord(code3)) < 0) {
                            PDFError.error(getPos(), "Unexpected end of file in flate stream");
                            this.eof = true;
                            this.endOfBlock = true;
                            this.remain = 0;
                            return -1;
                        }
                        int len2 = lengthDecode[code2].first + code3;
                        int code4 = getHuffmanCodeWord(this.distCodeTab);
                        if (code4 < 0) {
                            PDFError.error(getPos(), "Unexpected end of file in flate stream");
                            this.eof = true;
                            this.endOfBlock = true;
                            this.remain = 0;
                            return -1;
                        }
                        int code5 = distDecode[code4].bits;
                        if (code5 > 0 && (code5 = getCodeWord(code5)) < 0) {
                            PDFError.error(getPos(), "Unexpected end of file in flate stream");
                            this.eof = true;
                            this.endOfBlock = true;
                            this.remain = 0;
                            return -1;
                        }
                        int dist = distDecode[code4].first + code5;
                        int i = this.index;
                        int j = (this.index - dist) & windowMask;
                        this.remain = len2;
                        int tranSize = len2;
                        if (j < i) {
                            if (32768 - i < tranSize) {
                                tranSize = 32768 - i;
                            }
                            if (j + tranSize <= i) {
                                System.arraycopy(this.buf, j, this.buf, i, tranSize);
                            } else if (i - j == 1) {
                                Arrays.fill(this.buf, i, i + tranSize, this.buf[j]);
                            } else {
                                int k = i;
                                int sizeTransferred = 0;
                                while (sizeTransferred < tranSize) {
                                    int partTranSize = Math.min(k - j, tranSize - sizeTransferred);
                                    System.arraycopy(this.buf, j, this.buf, k, partTranSize);
                                    k += partTranSize;
                                    sizeTransferred += partTranSize;
                                }
                            }
                            len = len2 - tranSize;
                        } else {
                            if (32768 - j < tranSize) {
                                tranSize = 32768 - j;
                            }
                            System.arraycopy(this.buf, j, this.buf, i, tranSize);
                            len = len2 - tranSize;
                        }
                        if (len > 0) {
                            int i2 = (i + tranSize) & windowMask;
                            int j2 = (j + tranSize) & windowMask;
                            int tranSize2 = Math.min(len, Math.min(32768 - i2, 32768 - j2));
                            if (j2 + tranSize2 <= i2 || i2 < j2) {
                                System.arraycopy(this.buf, j2, this.buf, i2, tranSize2);
                            } else if (i2 - j2 == 1) {
                                Arrays.fill(this.buf, i2, i2 + tranSize2, this.buf[j2]);
                            } else {
                                int k2 = i2;
                                int sizeTransferred2 = 0;
                                while (sizeTransferred2 < tranSize2) {
                                    int partTranSize2 = Math.min(k2 - j2, tranSize2 - sizeTransferred2);
                                    System.arraycopy(this.buf, j2, this.buf, k2, partTranSize2);
                                    k2 += partTranSize2;
                                    sizeTransferred2 += partTranSize2;
                                }
                            }
                            int len3 = len - tranSize2;
                            if (len3 > 0) {
                                int i3 = (i2 + tranSize2) & windowMask;
                                int j3 = (j2 + tranSize2) & windowMask;
                                if (j3 + len3 <= i3 || i3 < j3) {
                                    System.arraycopy(this.buf, j3, this.buf, i3, len3);
                                } else if (i3 - j3 == 1) {
                                    Arrays.fill(this.buf, i3, i3 + len3, this.buf[j3]);
                                } else {
                                    int k3 = i3;
                                    int sizeTransferred3 = 0;
                                    while (sizeTransferred3 < len3) {
                                        int partTranSize3 = Math.min(k3 - j3, len3 - sizeTransferred3);
                                        System.arraycopy(this.buf, j3, this.buf, k3, partTranSize3);
                                        k3 += partTranSize3;
                                        sizeTransferred3 += partTranSize3;
                                    }
                                }
                            }
                        }
                    }
                } else {
                    int len4 = this.blockLen < 32768 ? this.blockLen : 32768;
                    int i4 = 0;
                    int j4 = this.index;
                    while (i4 < len4) {
                        int c = this.str.getChar();
                        if (c == -1) {
                            this.eof = true;
                            this.endOfBlock = true;
                            break;
                        }
                        this.buf[j4] = (byte) c;
                        i4++;
                        j4 = (j4 + 1) & windowMask;
                    }
                    this.remain = i4;
                    this.blockLen -= len4;
                    if (this.blockLen == 0) {
                        this.endOfBlock = true;
                    }
                }
            }
            if (this.remain == 1) {
                outBuf[offset + count] = this.buf[this.index];
                count++;
                this.index = (this.index + 1) & windowMask;
                this.remain = 0;
            } else {
                int tranSize3 = this.remain;
                if (32768 - this.index < tranSize3) {
                    tranSize3 = 32768 - this.index;
                }
                if (outLen - count < tranSize3) {
                    tranSize3 = outLen - count;
                }
                System.arraycopy(this.buf, this.index, outBuf, offset + count, tranSize3);
                count += tranSize3;
                this.index = (this.index + tranSize3) & windowMask;
                this.remain -= tranSize3;
            }
        }
        return count;
    }

    private void readSome() {
        if (!this.endOfBlock || startBlock()) {
            if (this.compressedBlock) {
                int code1 = getHuffmanCodeWord(this.litCodeTab);
                if (code1 == -1) {
                    PDFError.error(getPos(), "Unexpected end of file in flate stream");
                    this.eof = true;
                    this.endOfBlock = true;
                    this.remain = 0;
                    return;
                }
                if (code1 < 256) {
                    this.buf[this.index] = (byte) code1;
                    this.remain = 1;
                    return;
                }
                if (code1 == 256) {
                    this.endOfBlock = true;
                    this.remain = 0;
                    return;
                }
                int code2 = code1 - 257;
                int code3 = lengthDecode[code2].bits;
                if (code3 > 0 && (code3 = getCodeWord(code3)) == -1) {
                    PDFError.error(getPos(), "Unexpected end of file in flate stream");
                    this.eof = true;
                    this.endOfBlock = true;
                    this.remain = 0;
                    return;
                }
                int len = lengthDecode[code2].first + code3;
                int code4 = getHuffmanCodeWord(this.distCodeTab);
                if (code4 == -1) {
                    PDFError.error(getPos(), "Unexpected end of file in flate stream");
                    this.eof = true;
                    this.endOfBlock = true;
                    this.remain = 0;
                    return;
                }
                int code5 = distDecode[code4].bits;
                if (code5 > 0 && (code5 = getCodeWord(code5)) == -1) {
                    PDFError.error(getPos(), "Unexpected end of file in flate stream");
                    this.eof = true;
                    this.endOfBlock = true;
                    this.remain = 0;
                    return;
                }
                int dist = distDecode[code4].first + code5;
                int i = this.index;
                int j = (this.index - dist) & windowMask;
                for (int k = 0; k < len; k++) {
                    this.buf[i] = this.buf[j];
                    i = (i + 1) & windowMask;
                    j = (j + 1) & windowMask;
                }
                this.remain = len;
                return;
            }
            int len2 = this.blockLen < 32768 ? this.blockLen : 32768;
            int i2 = 0;
            int j2 = this.index;
            while (i2 < len2) {
                int c = this.str.getChar();
                if (c == -1) {
                    this.eof = true;
                    this.endOfBlock = true;
                    break;
                } else {
                    this.buf[j2] = (byte) c;
                    i2++;
                    j2 = (j2 + 1) & windowMask;
                }
            }
            this.remain = i2;
            this.blockLen -= len2;
            if (this.blockLen == 0) {
                this.endOfBlock = true;
            }
        }
    }

    private boolean startBlock() {
        boolean ret = false;
        try {
            int blockHdr = getCodeWord(3);
            if ((blockHdr & 1) != 0) {
                this.eof = true;
            }
            int blockHdr2 = blockHdr >>> 1;
            if (blockHdr2 == 0) {
                this.compressedBlock = false;
                int c = this.str.getChar();
                if (c == -1) {
                    ret = false;
                    return ret;
                }
                this.blockLen = c & MotionEventCompat.ACTION_MASK;
                int c2 = this.str.getChar();
                if (c2 == -1) {
                    ret = false;
                    return ret;
                }
                this.blockLen |= (c2 & MotionEventCompat.ACTION_MASK) << 8;
                int c3 = this.str.getChar();
                if (c3 == -1) {
                    ret = false;
                    return ret;
                }
                int check = c3 & MotionEventCompat.ACTION_MASK;
                int c4 = this.str.getChar();
                if (c4 == -1) {
                    ret = false;
                    return ret;
                }
                if ((check | ((c4 & MotionEventCompat.ACTION_MASK) << 8)) != ((this.blockLen ^ (-1)) & SupportMenu.USER_MASK)) {
                    PDFError.error(getPos(), "Bad uncompressed block length in flate stream");
                }
                this.codeBuf = 0;
                this.codeSize = 0;
            } else if (blockHdr2 == 1) {
                this.compressedBlock = true;
                loadFixedCodes();
            } else {
                if (blockHdr2 != 2) {
                    ret = false;
                    return ret;
                }
                this.compressedBlock = true;
                if (!readDynamicCodes()) {
                    ret = false;
                    return ret;
                }
            }
            this.endOfBlock = false;
            ret = true;
            return ret;
        } finally {
            if (!ret) {
                PDFError.error(getPos(), "Bad block header in flate stream");
                this.eof = true;
                this.endOfBlock = true;
            }
        }
    }

    private void loadFixedCodes() {
        this.litCodeTab.len = fixedLitCodeTab.len;
        this.litCodeTab.val = fixedLitCodeTab.val;
        this.litCodeTab.maxLen = fixedLitCodeTab.maxLen;
        this.litCodeTab.maxLenMask = fixedLitCodeTab.maxLenMask;
        this.distCodeTab.len = fixedDistCodeTab.len;
        this.distCodeTab.val = fixedDistCodeTab.val;
        this.distCodeTab.maxLen = fixedDistCodeTab.maxLen;
        this.distCodeTab.maxLenMask = fixedDistCodeTab.maxLenMask;
    }

    private boolean readDynamicCodes() {
        int[] codeLenCodeLengths = new int[19];
        HuffmanTab codeLenCodeTab = new HuffmanTab();
        boolean ret = false;
        try {
            int numLitCodes = getCodeWord(5);
            if (numLitCodes == -1) {
                ret = false;
                return ret;
            }
            int numLitCodes2 = numLitCodes + 257;
            int numDistCodes = getCodeWord(5);
            if (numDistCodes == -1) {
                ret = false;
                return ret;
            }
            int numDistCodes2 = numDistCodes + 1;
            int numCodeLenCodes = getCodeWord(4);
            if (numCodeLenCodes == -1) {
                ret = false;
                return ret;
            }
            int numCodeLenCodes2 = numCodeLenCodes + 4;
            if (numLitCodes2 > maxLitCodes || numDistCodes2 > maxDistCodes || numCodeLenCodes2 > 19) {
                ret = false;
                return ret;
            }
            for (int i = 0; i < 19; i++) {
                codeLenCodeLengths[i] = 0;
            }
            for (int i2 = 0; i2 < numCodeLenCodes2; i2++) {
                int i3 = codeLenCodeMap[i2];
                int codeWord = getCodeWord(3);
                codeLenCodeLengths[i3] = codeWord;
                if (codeWord == -1) {
                    ret = false;
                    return ret;
                }
            }
            compHuffmanCodes(codeLenCodeLengths, 0, 19, codeLenCodeTab);
            int len = 0;
            int i4 = 0;
            while (i4 < numLitCodes2 + numDistCodes2) {
                int code = getHuffmanCodeWord(codeLenCodeTab);
                if (code == -1) {
                    ret = false;
                    return ret;
                }
                if (code == 16) {
                    int repeat = getCodeWord(2);
                    if (repeat == -1) {
                        ret = false;
                        return ret;
                    }
                    int repeat2 = repeat + 3;
                    if (i4 + repeat2 > numLitCodes2 + numDistCodes2) {
                        ret = false;
                        return ret;
                    }
                    while (repeat2 > 0) {
                        this.codeLengths[i4] = len;
                        repeat2--;
                        i4++;
                    }
                } else if (code == 17) {
                    int repeat3 = getCodeWord(3);
                    if (repeat3 == -1) {
                        ret = false;
                        return ret;
                    }
                    int repeat4 = repeat3 + 3;
                    if (i4 + repeat4 > numLitCodes2 + numDistCodes2) {
                        ret = false;
                        return ret;
                    }
                    len = 0;
                    while (repeat4 > 0) {
                        this.codeLengths[i4] = 0;
                        repeat4--;
                        i4++;
                    }
                } else if (code == 18) {
                    int repeat5 = getCodeWord(7);
                    if (repeat5 == -1) {
                        ret = false;
                        return ret;
                    }
                    int repeat6 = repeat5 + 11;
                    if (i4 + repeat6 > numLitCodes2 + numDistCodes2) {
                        ret = false;
                        return ret;
                    }
                    len = 0;
                    while (repeat6 > 0) {
                        this.codeLengths[i4] = 0;
                        repeat6--;
                        i4++;
                    }
                } else {
                    int i5 = i4 + 1;
                    len = code;
                    this.codeLengths[i4] = code;
                    i4 = i5;
                }
            }
            compHuffmanCodes(this.codeLengths, 0, numLitCodes2, this.litCodeTab);
            compHuffmanCodes(this.codeLengths, numLitCodes2, numDistCodes2, this.distCodeTab);
            ret = true;
            return ret;
        } finally {
            if (!ret) {
                PDFError.error(getPos(), "Bad dynamic code table in flate stream");
            }
        }
    }

    private void compHuffmanCodes(int[] lengths, int start, int n, HuffmanTab tab) {
        int tabMaxLen = 0;
        for (int val = 0; val < n; val++) {
            if (lengths[start + val] > tabMaxLen) {
                tabMaxLen = lengths[start + val];
            }
        }
        int tabSize = 1 << tabMaxLen;
        int[] tabLens = new int[tabSize];
        int[] tabVals = new int[tabSize];
        int len = 1;
        int code = 0;
        int skip = 2;
        while (len <= tabMaxLen) {
            int posEnd = start + n;
            for (int pos = start; pos < posEnd; pos++) {
                if (lengths[pos] == len) {
                    int code2 = 0;
                    int t = code;
                    for (int i = 0; i < len; i++) {
                        code2 = (code2 << 1) | (t & 1);
                        t >>= 1;
                    }
                    int val2 = pos - start;
                    for (int i2 = code2; i2 < tabSize; i2 += skip) {
                        tabLens[i2] = len;
                        tabVals[i2] = val2;
                    }
                    code++;
                }
            }
            len++;
            code <<= 1;
            skip <<= 1;
        }
        tab.len = tabLens;
        tab.val = tabVals;
        tab.maxLen = tabMaxLen;
        tab.maxLenMask = tabSize - 1;
    }

    private int getHuffmanCodeWord(HuffmanTab tab) {
        int c;
        while (this.codeSize < tab.maxLen && (c = this.str.getChar()) >= 0) {
            this.codeBuf |= c << this.codeSize;
            this.codeSize += 8;
        }
        int x = this.codeBuf & tab.maxLenMask;
        int tabLen = tab.len[x];
        if (this.codeSize >= tabLen && tabLen > 0) {
            this.codeBuf >>>= tabLen;
            this.codeSize -= tabLen;
            return tab.val[x];
        }
        return -1;
    }

    private int getCodeWord(int bits) {
        while (this.codeSize < bits) {
            int c = this.str.getChar();
            if (c < 0) {
                return -1;
            }
            this.codeBuf |= c << this.codeSize;
            this.codeSize += 8;
        }
        int c2 = this.codeBuf & ((1 << bits) - 1);
        this.codeBuf >>>= bits;
        this.codeSize -= bits;
        return c2;
    }

    @Override // com.cerience.reader.pdf.PDFStream
    String getPSFilter(int psLevel, String indent) {
        String s;
        if (psLevel < 3 || this.pred != null || (s = this.str.getPSFilter(psLevel, indent)) == null) {
            return null;
        }
        return String.valueOf(s) + indent + "/FlateDecode filter\n";
    }

    @Override // com.cerience.reader.pdf.PDFStream
    boolean isBinary(boolean last) {
        return this.str.isBinary(true);
    }
}
