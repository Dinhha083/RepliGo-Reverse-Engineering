package com.cerience.reader.pdf;

import com.cerience.reader.fofi.FoFiBase;
import com.cerience.reader.fofi.FoFiTrueType;
import com.cerience.reader.fofi.FoFiType1C;
import java.util.Enumeration;
import java.util.Hashtable;

/* JADX INFO: loaded from: classes.dex */
class GfxFontDict {
    private Hashtable<String, GfxFont> tags = new Hashtable<>(20);

    GfxFontDict(XRef xref, PDFRef fontDictRef, PDFDict fontDict, OutputDev out, int startPercent, int stopPercent) {
        int gen;
        PDFRef r;
        GfxFont font;
        byte[] buf;
        int i = 0;
        int numFonts = fontDict.size();
        int curProgress = startPercent;
        Enumeration keys = fontDict.keys();
        while (keys.hasMoreElements()) {
            String tag = (String) keys.nextElement();
            Object obj2 = null;
            Object obj1 = fontDict.lookupNF(tag);
            if (obj1 instanceof PDFRef) {
                r = (PDFRef) obj1;
                font = (GfxFont) xref.objCacheGet(r.getNum());
                if (font == null) {
                    obj2 = xref.fetch(r);
                }
            } else {
                if (fontDictRef != null) {
                    gen = 100000 + fontDictRef.getNum();
                } else {
                    gen = 999999;
                }
                r = new PDFRef(100000 + i, gen);
                font = (GfxFont) xref.objCacheGet(r.getNum());
                if (font == null) {
                    obj2 = obj1;
                }
            }
            if (font == null) {
                if (obj2 instanceof PDFDict) {
                    font = GfxFont.makeFont(xref, tag, r, (PDFDict) obj2);
                    if (font != null) {
                        font.fontSrc = 4;
                        if (font.embFontID != null) {
                            font.fontSrc = 1;
                            if (font.type == 6) {
                                FoFiBase ff = null;
                                if (font.embFontID != null && (ff = (FoFiBase) xref.objCacheGet(font.embFontID.getNum())) == null) {
                                    ff = new FoFiTrueType(font.embFontStr);
                                    if (!ff.init()) {
                                        ff = null;
                                    }
                                }
                                if (ff == null) {
                                    font.fontSrc = 4;
                                } else {
                                    if (ff.creationDate == -1486333696) {
                                        font.bHintedFont = true;
                                    }
                                    font.fontFile = ff;
                                    font.glyphPaths = ff.glyphPaths;
                                    font.glyphPathLoaded = ff.glyphPathLoaded;
                                    font.charToGlyphTable = ((Gfx8BitFont) font).getCodeToGIDMap((FoFiTrueType) ff);
                                    font.glyphBoxHeight = ff.glyphBoxHeight;
                                }
                            } else if (font.type == 3) {
                                if (font.charToGlyphTable != null && font.fontFile != null && font.fontFile.glyphNameTable != null) {
                                    FoFiBase ff2 = font.fontFile;
                                    font.glyphPaths = ff2.glyphPaths;
                                    font.glyphPathLoaded = ff2.glyphPathLoaded;
                                    String[] encoding = ((Gfx8BitFont) font).getEncoding();
                                    mapEncodingNames(encoding, ff2.glyphNameTable, font.charToGlyphTable);
                                } else {
                                    font.fontSrc = 4;
                                }
                            } else if (font.type == 2) {
                                if (font.charToGlyphTable != null && font.fontFile != null && font.fontFile.glyphNameTable != null) {
                                    FoFiBase ff3 = font.fontFile;
                                    font.glyphPaths = ff3.glyphPaths;
                                    font.glyphPathLoaded = ff3.glyphPathLoaded;
                                    String[] encoding2 = ((Gfx8BitFont) font).getEncoding();
                                    mapEncodingNames(encoding2, ff3.glyphNameTable, font.charToGlyphTable);
                                    font.glyphBoxHeight = ff3.glyphBoxHeight;
                                } else {
                                    font.fontSrc = 4;
                                }
                            } else if (font.type == 11) {
                                FoFiBase ff4 = null;
                                if (font.embFontID != null && (ff4 = (FoFiBase) xref.objCacheGet(font.embFontID.getNum())) == null) {
                                    ff4 = new FoFiTrueType(font.embFontStr);
                                    if (!ff4.init()) {
                                        ff4 = null;
                                    }
                                }
                                if (ff4 == null || ff4.glyphPaths == null) {
                                    font.fontSrc = 4;
                                } else {
                                    if (ff4.creationDate == -1486333696) {
                                        font.bHintedFont = true;
                                    }
                                    font.glyphPaths = ff4.glyphPaths;
                                    font.glyphPathLoaded = ff4.glyphPathLoaded;
                                    int nGlyphs = font.glyphPaths.length;
                                    int[] CIDToGID = ((GfxCIDFont) font).getCIDToGID();
                                    int CIDToGIDLen = ((GfxCIDFont) font).getCIDToGIDLen();
                                    font.charToGlyphTable = new int[Math.max(256, Math.max(nGlyphs, CIDToGIDLen))];
                                    if (CIDToGIDLen > 0) {
                                        for (int n = 0; n < CIDToGIDLen; n++) {
                                            font.charToGlyphTable[n] = CIDToGID[n];
                                        }
                                    } else {
                                        for (int n2 = 0; n2 < nGlyphs; n2++) {
                                            font.charToGlyphTable[n2] = n2;
                                        }
                                    }
                                    font.fontFile = ff4;
                                    font.glyphBoxHeight = ff4.glyphBoxHeight;
                                }
                            } else if (font.type == 9) {
                                FoFiBase ff5 = null;
                                if (font.embFontID != null && (ff5 = (FoFiBase) xref.objCacheGet(font.embFontID.getNum())) == null && (buf = FoFiBase.readEmbFontFile(font.embFontStr)) != null) {
                                    ff5 = FoFiType1C.make(buf, buf.length);
                                }
                                if (ff5 != null) {
                                    font.fontFile = ff5;
                                    font.glyphPaths = ff5.glyphPaths;
                                    font.glyphPathLoaded = ff5.glyphPathLoaded;
                                    font.charToGlyphTable = new int[ff5.charToGlyphTable.length];
                                    System.arraycopy(ff5.charToGlyphTable, 0, font.charToGlyphTable, 0, ff5.charToGlyphTable.length);
                                    font.glyphBoxHeight = ff5.glyphBoxHeight;
                                } else {
                                    font.fontSrc = 4;
                                }
                            } else {
                                font.fontSrc = 4;
                            }
                            if (font.fontFile != null) {
                                xref.objCachePut(font.embFontID.getNum(), font.fontFile);
                            }
                        } else if (font.baseTrueTypeFont != null) {
                            String[] encoding3 = ((Gfx8BitFont) font).getEncoding();
                            font.fontFile = font.baseTrueTypeFont;
                            font.glyphPaths = font.baseTrueTypeFont.glyphPaths;
                            font.glyphPathLoaded = font.baseTrueTypeFont.glyphPathLoaded;
                            font.glyphBoxHeight = font.baseTrueTypeFont.glyphBoxHeight;
                            font.charToGlyphTable = new int[256];
                            FoFiTrueType ttFont = (FoFiTrueType) font.fontFile;
                            boolean bHasDifferences = ((Gfx8BitFont) font).getHasDifferences();
                            boolean bUseBaseFont = true;
                            for (int num = 0; num < 256; num++) {
                                String charName = encoding3[num];
                                if (charName != null) {
                                    font.charToGlyphTable[num] = ttFont.mapNameToGID(charName);
                                    if (font.charToGlyphTable[num] == 0) {
                                        if (charName.equals("mu")) {
                                            font.charToGlyphTable[num] = ttFont.mapNameToGID("mu1");
                                        } else if (charName.equals("Omega")) {
                                            font.charToGlyphTable[num] = ttFont.mapNameToGID("Ohm");
                                        } else if (charName.equals(".notdef")) {
                                            font.charToGlyphTable[num] = 0;
                                        } else if (bHasDifferences) {
                                            bUseBaseFont = false;
                                        }
                                    }
                                }
                            }
                            if (bUseBaseFont) {
                                font.setFontSrc(2);
                            } else {
                                font.setFontSrc(4);
                                font.charToGlyphTable = null;
                                font.baseTrueTypeFont = null;
                            }
                        }
                        if (font.type == 5) {
                            font.fontSrc = 3;
                            font.glyphBoxHeight = font.fontBBox[3] - font.fontBBox[1];
                            if (font.glyphBoxHeight <= 0.0f) {
                                if (font.fontMat[3] > 0.0f) {
                                    font.glyphBoxHeight = 1.0f / font.fontMat[3];
                                } else {
                                    font.glyphBoxHeight = 1.0f;
                                }
                            }
                        }
                        xref.objCachePut(r.getNum(), font);
                    }
                } else {
                    PDFError.error(-1, "font resource is not a dictionary");
                }
            }
            if (font != null) {
                this.tags.put(tag, font);
            }
            i++;
            if (out != null) {
                if (!out.cancelled()) {
                    int newProgress = startPercent + (((stopPercent - startPercent) * i) / numFonts);
                    if (newProgress != curProgress) {
                        out.updateProgress(6, newProgress);
                        curProgress = newProgress;
                    }
                } else {
                    return;
                }
            }
        }
    }

    GfxFont lookup(String tag) {
        return this.tags.get(tag);
    }

    private void mapEncodingNames(String[] encoding, String[] glyphNameTable, int[] charToGlyphTable) {
        int nGlyphs = glyphNameTable.length;
        Hashtable<String, Integer> glyphNameHash = new Hashtable<>();
        for (int j = 0; j < nGlyphs; j++) {
            String glyphName = glyphNameTable[j];
            if (glyphName != null) {
                glyphNameHash.put(glyphName, Integer.valueOf(j));
            }
        }
        int notdef = 0;
        Integer notdefInt = glyphNameHash.get(".notdef");
        if (notdefInt != null) {
            notdef = notdefInt.intValue();
        }
        for (int k = 0; k < 256; k++) {
            String encodingName = encoding[k];
            if (encodingName != null) {
                Integer n = glyphNameHash.get(encodingName);
                if (n != null) {
                    charToGlyphTable[k] = n.intValue();
                } else {
                    charToGlyphTable[k] = notdef;
                }
            }
        }
    }
}
