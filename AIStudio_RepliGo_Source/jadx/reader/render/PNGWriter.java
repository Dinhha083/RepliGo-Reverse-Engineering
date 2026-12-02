package com.cerience.reader.render;

import android.support.v4.view.MotionEventCompat;
import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.zip.Adler32;
import java.util.zip.CRC32;

/* JADX INFO: loaded from: classes.dex */
public class PNGWriter {
    int bitDepth;
    int comps;
    int height;
    int indexComps;
    int width;

    public PNGWriter(int widthA, int heightA, int bitDepthA, int compsA) {
        this.width = widthA;
        this.height = heightA;
        this.bitDepth = bitDepthA;
        this.comps = compsA;
    }

    private void writeIEND(DataOutputStream dos) throws IOException, OutOfMemoryError {
        Chunk chunk = new Chunk(1229278788, 0);
        chunk.writeOut(dos);
    }

    private void writeIDAT(DataOutputStream dos, byte[] imgData, int imageDataSize, boolean bCompressed) throws IOException, OutOfMemoryError {
        int size = bCompressed ? imageDataSize + 12 : 0;
        Chunk chunk = new Chunk(1229209940, size);
        if (!bCompressed) {
            Adler32 adler32 = new Adler32();
            chunk.writeByte(120);
            chunk.writeByte(1);
            int widthBytes = (((this.width * this.comps) * this.bitDepth) + 7) / 8;
            int outputWidthBytes = widthBytes + 1;
            int linesInBlock = Math.min(this.height, 32000 / outputWidthBytes);
            byte[] buf = new byte[linesInBlock * outputWidthBytes];
            int linesWritten = 0;
            int bytesInBlock = 0;
            for (int i = 0; i < this.height; i++) {
                if (linesWritten == 0) {
                    bytesInBlock = linesInBlock * outputWidthBytes;
                    byte b = 0;
                    if (i + linesInBlock == this.height) {
                        b = 1;
                    }
                    chunk.writeByte(b);
                    byte b2 = (byte) bytesInBlock;
                    chunk.writeByte(b2);
                    byte b3 = (byte) (bytesInBlock >> 8);
                    chunk.writeByte(b3);
                    byte b4 = (byte) (65535 ^ bytesInBlock);
                    chunk.writeByte(b4);
                    byte b5 = (byte) ((65535 ^ bytesInBlock) >> 8);
                    chunk.writeByte(b5);
                }
                buf[linesWritten * outputWidthBytes] = 0;
                System.arraycopy(imgData, i * widthBytes, buf, (linesWritten * outputWidthBytes) + 1, widthBytes);
                linesWritten++;
                if (linesWritten == linesInBlock) {
                    adler32.update(buf, 0, bytesInBlock);
                    chunk.write(buf, 0, bytesInBlock);
                    linesWritten = 0;
                    linesInBlock = Math.min((this.height - i) - 1, 32000 / outputWidthBytes);
                }
            }
            int adler = (int) adler32.getValue();
            chunk.writeInt(adler);
        } else {
            chunk.write(imgData, 0, imageDataSize);
        }
        chunk.writeOut(dos);
    }

    private void writeIHDR(DataOutputStream dos, byte[] color) throws IOException, OutOfMemoryError {
        Chunk chunk = new Chunk(1229472850, 0);
        chunk.writeInt(this.width);
        chunk.writeInt(this.height);
        chunk.writeByte(this.bitDepth);
        if (this.bitDepth == 1 || (this.comps == 1 && color != null)) {
            chunk.writeByte(3);
        } else if (this.comps == 1 && color == null) {
            chunk.writeByte(0);
        } else {
            chunk.writeByte(2);
        }
        chunk.writeByte(0);
        chunk.writeByte(0);
        chunk.writeByte(0);
        chunk.writeOut(dos);
    }

    private void writePalette(DataOutputStream dos, byte[] color, boolean bInvert) throws IOException, OutOfMemoryError {
        Chunk chunk = new Chunk(1347179589, 0);
        if (this.bitDepth == 1) {
            if (!bInvert) {
                if (color != null) {
                    chunk.writeByte(color[0]);
                    chunk.writeByte(color[1]);
                    chunk.writeByte(color[2]);
                    if (color.length == 6) {
                        chunk.writeByte(color[3]);
                        chunk.writeByte(color[4]);
                        chunk.writeByte(color[5]);
                    } else {
                        chunk.writeByte(0);
                        chunk.writeByte(0);
                        chunk.writeByte(0);
                    }
                } else {
                    chunk.writeByte(MotionEventCompat.ACTION_MASK);
                    chunk.writeByte(MotionEventCompat.ACTION_MASK);
                    chunk.writeByte(MotionEventCompat.ACTION_MASK);
                    chunk.writeByte(0);
                    chunk.writeByte(0);
                    chunk.writeByte(0);
                }
            } else if (color != null) {
                if (color.length == 6) {
                    chunk.writeByte(color[3]);
                    chunk.writeByte(color[4]);
                    chunk.writeByte(color[5]);
                } else {
                    chunk.writeByte(0);
                    chunk.writeByte(0);
                    chunk.writeByte(0);
                }
                chunk.writeByte(color[0]);
                chunk.writeByte(color[1]);
                chunk.writeByte(color[2]);
            } else {
                chunk.writeByte(0);
                chunk.writeByte(0);
                chunk.writeByte(0);
                chunk.writeByte(MotionEventCompat.ACTION_MASK);
                chunk.writeByte(MotionEventCompat.ACTION_MASK);
                chunk.writeByte(MotionEventCompat.ACTION_MASK);
            }
        } else {
            for (byte b : color) {
                chunk.writeByte(b);
            }
        }
        chunk.writeOut(dos);
    }

    private void writeTransparency(DataOutputStream dos, byte[] color, byte[] alpha, boolean bInvert) throws IOException, OutOfMemoryError {
        Chunk chunk = new Chunk(1951551059, 0);
        if (this.bitDepth == 1) {
            if (!bInvert) {
                chunk.writeByte(MotionEventCompat.ACTION_MASK);
                chunk.writeByte(0);
            } else {
                chunk.writeByte(0);
                chunk.writeByte(MotionEventCompat.ACTION_MASK);
            }
        } else if (this.comps == 3) {
            chunk.writeByte(0);
            chunk.writeByte(color[0]);
            chunk.writeByte(0);
            chunk.writeByte(color[1]);
            chunk.writeByte(0);
            chunk.writeByte(color[2]);
        } else if (alpha != null) {
            chunk.write(alpha, 0, alpha.length);
        }
        chunk.writeOut(dos);
    }

    public void writePNGHeader(DataOutputStream dos, byte[] color, byte[] alpha, boolean bTransparent, boolean bInvert) throws IOException, OutOfMemoryError {
        writeSignature(dos);
        writeIHDR(dos, color);
        if (this.bitDepth == 1 || (this.comps == 1 && color != null)) {
            writePalette(dos, color, bInvert);
        }
        if (bTransparent) {
            writeTransparency(dos, color, alpha, bInvert);
        }
    }

    public void writePNG(DataOutputStream dos, byte[] imgData, int imageDataSize, boolean bCompressed, byte[] color, byte[] alpha, boolean bTransparent, boolean bInvert) throws IOException, OutOfMemoryError {
        writeSignature(dos);
        writeIHDR(dos, color);
        if (this.bitDepth == 1 || (this.comps == 1 && color != null)) {
            writePalette(dos, color, bInvert);
        }
        if (bTransparent) {
            writeTransparency(dos, color, alpha, bInvert);
        }
        writeIDAT(dos, imgData, imageDataSize, bCompressed);
        writeIEND(dos);
    }

    private void writeSignature(DataOutputStream dos) throws IOException, OutOfMemoryError {
        dos.writeByte(137);
        dos.writeByte(80);
        dos.writeByte(78);
        dos.writeByte(71);
        dos.writeByte(13);
        dos.writeByte(10);
        dos.writeByte(26);
        dos.writeByte(10);
    }

    private final class Chunk {
        ByteArrayOutputStream bos;
        CRC32 crcEngine;
        DataOutputStream dos;
        int type;

        public Chunk(int typeA, int size) {
            this.crcEngine = new CRC32();
            this.crcEngine = new CRC32();
            if (size > 0) {
                this.bos = new ByteArrayOutputStream(size);
            } else {
                this.bos = new ByteArrayOutputStream();
            }
            this.dos = new DataOutputStream(this.bos);
            this.type = typeA;
            updateCRC(this.type);
        }

        private void updateCRC(int v) {
            this.crcEngine.update((v >> 24) & MotionEventCompat.ACTION_MASK);
            this.crcEngine.update((v >> 16) & MotionEventCompat.ACTION_MASK);
            this.crcEngine.update((v >> 8) & MotionEventCompat.ACTION_MASK);
            this.crcEngine.update(v & MotionEventCompat.ACTION_MASK);
        }

        public void write(byte[] b, int off, int len) throws IOException, OutOfMemoryError {
            this.dos.write(b, off, len);
            this.crcEngine.update(b, off, len);
        }

        public void writeByte(int b) throws IOException, OutOfMemoryError {
            this.dos.writeByte(b);
            this.crcEngine.update(b);
        }

        public void writeInt(int v) throws IOException, OutOfMemoryError {
            this.dos.writeInt(v);
            updateCRC(v);
        }

        public void writeOut(DataOutputStream out) throws IOException, OutOfMemoryError {
            this.dos.flush();
            out.writeInt(this.bos.size());
            out.writeInt(this.type);
            this.bos.writeTo(out);
            int crc = (int) this.crcEngine.getValue();
            out.writeInt(crc);
        }
    }
}
