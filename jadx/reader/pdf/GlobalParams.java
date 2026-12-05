package com.cerience.reader.pdf;

import android.support.v4.view.MotionEventCompat;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.StringTokenizer;
import java.util.Vector;
import org.apache.commons.lang.StringUtils;

/* JADX INFO: loaded from: classes.dex */
public class GlobalParams {
    private static final int cidToUnicodeCacheSize = 4;
    static final int eolDOS = 2;
    static final int eolMac = 3;
    static final int eolUnix = 1;
    public static GlobalParams obj = null;
    static final int psLevel1 = 1;
    static final int psLevel1Sep = 2;
    static final int psLevel2 = 3;
    static final int psLevel2Sep = 4;
    static final int psLevel3 = 5;
    static final int psLevel3Sep = 6;
    private static final int unicodeToUnicodeCacheSize = 4;
    private String baseDir;
    private CMapCache cMapCache;
    private Hashtable<String, Vector<String>> cMapDirs;
    private CharCodeToUnicodeCache cidToUnicodeCache;
    private Hashtable<String, String> cidToUnicodes;
    private boolean errQuiet;
    private Vector<String> fontDirs;
    private NameToCharCode macRomanReverseMap = new NameToCharCode();
    private boolean mapNumericCharNames;
    private boolean mapUnknownCharNames;
    private NameToCharCode nameToUnicode;
    private boolean printCommands;
    private boolean psASCIIHex;
    boolean psCenter;
    boolean psCrop;
    private boolean psDuplex;
    private boolean psEmbedCIDPostScript;
    private boolean psEmbedCIDTrueType;
    private boolean psEmbedTrueType;
    private boolean psEmbedType1;
    boolean psExpandSmaller;
    private String psFile;
    private Hashtable<String, PSFontParam> psFonts;
    private Vector<PSFontParam> psFonts16;
    private int psImageableLLX;
    private int psImageableLLY;
    private int psImageableURX;
    private int psImageableURY;
    private int psLevel;
    private Vector<PSFontParam> psNamedFonts16;
    private boolean psOPI;
    private int psPaperHeight;
    private int psPaperWidth;
    private boolean psPreload;
    boolean psShrinkLarger;
    private Hashtable<String, UnicodeMap> residentUnicodeMaps;
    private int textEOL;
    private String textEncoding;
    private boolean textKeepTinyChars;
    private boolean textPageBreaks;
    private Vector<String> toUnicodeDirs;
    private UnicodeMapCache unicodeMapCache;
    private Hashtable<String, String> unicodeMaps;
    private CharCodeToUnicodeCache unicodeToUnicodeCache;
    private Hashtable<String, String> unicodeToUnicodes;

    static void init(String cfgFileName) {
        obj = new GlobalParams(cfgFileName);
    }

    private GlobalParams(String cfgFileName) {
        for (int i = MotionEventCompat.ACTION_MASK; i >= 0; i--) {
            if (FontEncodingTables.macRomanEncoding[i] != null) {
                this.macRomanReverseMap.add(FontEncodingTables.macRomanEncoding[i], i);
            }
        }
        this.baseDir = StringUtils.EMPTY;
        this.nameToUnicode = new NameToCharCode();
        this.cidToUnicodes = new Hashtable<>();
        this.unicodeToUnicodes = new Hashtable<>();
        this.residentUnicodeMaps = new Hashtable<>();
        this.unicodeMaps = new Hashtable<>();
        this.cMapDirs = new Hashtable<>();
        this.toUnicodeDirs = new Vector<>();
        this.psPaperWidth = 612;
        this.psPaperHeight = 792;
        this.psImageableLLY = 0;
        this.psImageableLLX = 0;
        this.psImageableURX = this.psPaperWidth;
        this.psImageableURY = this.psPaperHeight;
        this.psCrop = true;
        this.psExpandSmaller = false;
        this.psShrinkLarger = true;
        this.psCenter = true;
        this.psDuplex = false;
        this.psLevel = 3;
        this.psFile = null;
        this.psFonts = new Hashtable<>();
        this.psNamedFonts16 = new Vector<>();
        this.psFonts16 = new Vector<>();
        this.psEmbedType1 = true;
        this.psEmbedTrueType = true;
        this.psEmbedCIDPostScript = true;
        this.psEmbedCIDTrueType = true;
        this.psPreload = false;
        this.psOPI = false;
        this.psASCIIHex = false;
        this.textEncoding = "Latin1";
        this.textEOL = 1;
        this.textPageBreaks = true;
        this.textKeepTinyChars = false;
        this.fontDirs = new Vector<>();
        this.mapNumericCharNames = true;
        this.mapUnknownCharNames = false;
        this.printCommands = false;
        this.errQuiet = true;
        this.cidToUnicodeCache = new CharCodeToUnicodeCache(4);
        this.unicodeToUnicodeCache = new CharCodeToUnicodeCache(4);
        this.unicodeMapCache = new UnicodeMapCache();
        this.cMapCache = new CMapCache();
        for (int i2 = 0; i2 < NameToUnicodeTable.tab.length; i2++) {
            this.nameToUnicode.add(NameToUnicodeTable.tab[i2].name, NameToUnicodeTable.tab[i2].f147u);
        }
        UnicodeMap map = new TableUnicodeMap("Latin1", false, UnicodeMapTables.latin1UnicodeMapRanges);
        this.residentUnicodeMaps.put(map.getEncodingName(), map);
        UnicodeMap map2 = new TableUnicodeMap("ASCII7", false, UnicodeMapTables.ascii7UnicodeMapRanges);
        this.residentUnicodeMaps.put(map2.getEncodingName(), map2);
        UnicodeMap map3 = new TableUnicodeMap("Symbol", false, UnicodeMapTables.symbolUnicodeMapRanges);
        this.residentUnicodeMaps.put(map3.getEncodingName(), map3);
        UnicodeMap map4 = new TableUnicodeMap("ZapfDingbats", false, UnicodeMapTables.zapfDingbatsUnicodeMapRanges);
        this.residentUnicodeMaps.put(map4.getEncodingName(), map4);
        UnicodeMap map5 = new UTF8UnicodeMap();
        this.residentUnicodeMaps.put(map5.getEncodingName(), map5);
        UnicodeMap map6 = new UCS2UnicodeMap();
        this.residentUnicodeMaps.put(map6.getEncodingName(), map6);
        if (cfgFileName != null) {
            try {
                RandomAccessFile f = new RandomAccessFile(cfgFileName, "r");
                try {
                    parseFile(cfgFileName, f);
                    f.close();
                } catch (FileNotFoundException e) {
                } catch (IOException e2) {
                }
            } catch (FileNotFoundException e3) {
            } catch (IOException e4) {
            }
        }
    }

    private void parseFile(String fileName, RandomAccessFile f) {
        int line = 1;
        while (true) {
            try {
                String buf = f.readLine();
                if (buf != null) {
                    parseLine(buf, fileName, line);
                    line++;
                } else {
                    return;
                }
            } catch (IOException exc) {
                PDFError.error(-1, exc.getMessage());
                return;
            }
        }
    }

    void parseLine(String buf, String fileName, int line) {
        int i2;
        Vector<String> tokens = new Vector<>();
        int i1 = 0;
        while (i1 < buf.length()) {
            while (i1 < buf.length() && Lexer.isSpace(buf.charAt(i1))) {
                i1++;
            }
            if (i1 == buf.length()) {
                break;
            }
            if (buf.charAt(i1) == '\"' || buf.charAt(i1) == '\'') {
                i2 = i1 + 1;
                while (i2 < buf.length() && buf.charAt(i2) != buf.charAt(i1)) {
                    i2++;
                }
                i1++;
            } else {
                i2 = i1 + 1;
                while (i2 < buf.length() && !Lexer.isSpace(buf.charAt(i2))) {
                    i2++;
                }
            }
            tokens.add(buf.substring(i1, i2));
            i1 = i2 < buf.length() ? i2 + 1 : i2;
        }
        if (tokens.size() > 0 && !tokens.elementAt(0).startsWith("#")) {
            String cmd = tokens.elementAt(0);
            if (cmd.equals("include")) {
                if (tokens.size() == 2) {
                    String incFile = tokens.elementAt(1);
                    try {
                        RandomAccessFile f2 = new RandomAccessFile(incFile, "r");
                        parseFile(incFile, f2);
                        f2.close();
                        return;
                    } catch (FileNotFoundException e) {
                        PDFError.error(-1, "Couldn't find included config file: '" + incFile + "' (" + fileName + ":" + line + ")");
                        return;
                    } catch (IOException exc) {
                        PDFError.error(-1, exc.getMessage());
                        return;
                    }
                }
                PDFError.error(-1, "Bad 'include' config file command (" + fileName + ":" + line + ")");
                return;
            }
            if (cmd.equals("nameToUnicode")) {
                parseNameToUnicode(tokens, fileName, line);
                return;
            }
            if (cmd.equals("cidToUnicode")) {
                parseCIDToUnicode(tokens, fileName, line);
                return;
            }
            if (cmd.equals("unicodeToUnicode")) {
                parseUnicodeToUnicode(tokens, fileName, line);
                return;
            }
            if (cmd.equals("unicodeMap")) {
                parseUnicodeMap(tokens, fileName, line);
                return;
            }
            if (cmd.equals("cMapDir")) {
                parseCMapDir(tokens, fileName, line);
                return;
            }
            if (cmd.equals("toUnicodeDir")) {
                parseToUnicodeDir(tokens, fileName, line);
                return;
            }
            if (cmd.equals("psFile")) {
                parsePSFile(tokens, fileName, line);
                return;
            }
            if (cmd.equals("psFont")) {
                parsePSFont(tokens, fileName, line);
                return;
            }
            if (cmd.equals("psNamedFont16")) {
                parsePSFont16("psNamedFont16", this.psNamedFonts16, tokens, fileName, line);
                return;
            }
            if (cmd.equals("psFont16")) {
                parsePSFont16("psFont16", this.psFonts16, tokens, fileName, line);
                return;
            }
            if (cmd.equals("psPaperSize")) {
                parsePSPaperSize(tokens, fileName, line);
                return;
            }
            if (cmd.equals("psImageableArea")) {
                parsePSImageableArea(tokens, fileName, line);
                return;
            }
            if (cmd.equals("psCrop")) {
                this.psCrop = parseYesNo("psCrop", this.psCrop, tokens, fileName, line);
                return;
            }
            if (cmd.equals("psExpandSmaller")) {
                this.psExpandSmaller = parseYesNo("psExpandSmaller", this.psExpandSmaller, tokens, fileName, line);
                return;
            }
            if (cmd.equals("psShrinkLarger")) {
                this.psShrinkLarger = parseYesNo("psShrinkLarger", this.psShrinkLarger, tokens, fileName, line);
                return;
            }
            if (cmd.equals("psCenter")) {
                this.psCenter = parseYesNo("psCenter", this.psCenter, tokens, fileName, line);
                return;
            }
            if (cmd.equals("psDuplex")) {
                this.psDuplex = parseYesNo("psDuplex", this.psDuplex, tokens, fileName, line);
                return;
            }
            if (cmd.equals("psLevel")) {
                parsePSLevel(tokens, fileName, line);
                return;
            }
            if (cmd.equals("psEmbedType1Fonts")) {
                this.psEmbedType1 = parseYesNo("psEmbedType1", this.psEmbedType1, tokens, fileName, line);
                return;
            }
            if (cmd.equals("psEmbedTrueTypeFonts")) {
                this.psEmbedTrueType = parseYesNo("psEmbedTrueType", this.psEmbedTrueType, tokens, fileName, line);
                return;
            }
            if (cmd.equals("psEmbedCIDPostScriptFonts")) {
                this.psEmbedCIDPostScript = parseYesNo("psEmbedCIDPostScript", this.psEmbedCIDPostScript, tokens, fileName, line);
                return;
            }
            if (cmd.equals("psEmbedCIDTrueTypeFonts")) {
                this.psEmbedCIDTrueType = parseYesNo("psEmbedCIDTrueType", this.psEmbedCIDTrueType, tokens, fileName, line);
                return;
            }
            if (cmd.equals("psPreload")) {
                this.psPreload = parseYesNo("psPreload", this.psPreload, tokens, fileName, line);
                return;
            }
            if (cmd.equals("psOPI")) {
                this.psOPI = parseYesNo("psOPI", this.psOPI, tokens, fileName, line);
                return;
            }
            if (cmd.equals("psASCIIHex")) {
                this.psASCIIHex = parseYesNo("psASCIIHex", this.psASCIIHex, tokens, fileName, line);
                return;
            }
            if (cmd.equals("textEncoding")) {
                parseTextEncoding(tokens, fileName, line);
                return;
            }
            if (cmd.equals("textEOL")) {
                parseTextEOL(tokens, fileName, line);
                return;
            }
            if (cmd.equals("textPageBreaks")) {
                this.textPageBreaks = parseYesNo("textPageBreaks", this.textPageBreaks, tokens, fileName, line);
                return;
            }
            if (cmd.equals("textKeepTinyChars")) {
                this.textKeepTinyChars = parseYesNo("textKeepTinyChars", this.textKeepTinyChars, tokens, fileName, line);
                return;
            }
            if (cmd.equals("fontDir")) {
                parseFontDir(tokens, fileName, line);
                return;
            }
            if (cmd.equals("mapNumericCharNames")) {
                this.mapNumericCharNames = parseYesNo("mapNumericCharNames", this.mapNumericCharNames, tokens, fileName, line);
                return;
            }
            if (cmd.equals("mapUnknownCharNames")) {
                this.mapUnknownCharNames = parseYesNo("mapUnknownCharNames", this.mapUnknownCharNames, tokens, fileName, line);
                return;
            }
            if (cmd.equals("printCommands")) {
                this.printCommands = parseYesNo("printCommands", this.printCommands, tokens, fileName, line);
                return;
            }
            if (cmd.equals("errQuiet")) {
                this.errQuiet = parseYesNo("errQuiet", this.errQuiet, tokens, fileName, line);
            } else if (cmd.equals("fontpath") || cmd.equals("fontmap")) {
                PDFError.error(-1, "Unknown config file command");
            } else {
                PDFError.error(-1, "Unknown config file command '" + cmd + "' (" + fileName + ":" + line + ")");
            }
        }
    }

    private void parseNameToUnicode(Vector<String> tokens, String fileName, int line) {
        if (tokens.size() != 2) {
            PDFError.error(-1, "Bad 'nameToUnicode' config file command (" + fileName + ":" + line + ")");
            return;
        }
        String name = tokens.elementAt(1);
        try {
            RandomAccessFile f = new RandomAccessFile(name, "r");
            int line2 = 1;
            while (true) {
                try {
                    String buf = f.readLine();
                    if (buf != null) {
                        StringTokenizer st = new StringTokenizer(buf, " \t\r\n");
                        if (st.countTokens() >= 2) {
                            String tok1 = st.nextToken();
                            String tok2 = st.nextToken();
                            try {
                                int u = Integer.parseInt(tok1, 16);
                                this.nameToUnicode.add(tok2, u);
                            } catch (NumberFormatException e) {
                                PDFError.error(-1, "Bad line in 'nameToUnicode' file (" + name + ":" + line2 + ")");
                            }
                        } else {
                            PDFError.error(-1, "Bad line in 'nameToUnicode' file (" + name + ":" + line2 + ")");
                        }
                        line2++;
                    } else {
                        f.close();
                        return;
                    }
                } catch (IOException exc) {
                    PDFError.error(-1, exc.getMessage());
                    return;
                }
                PDFError.error(-1, exc.getMessage());
                return;
            }
        } catch (FileNotFoundException e2) {
            PDFError.error(-1, "Couldn't open 'nameToUnicode' file '" + name + "'");
        }
    }

    private void parseCIDToUnicode(Vector<String> tokens, String fileName, int line) {
        if (tokens.size() != 3) {
            PDFError.error(-1, "Bad 'cidToUnicode' config file command (" + fileName + ":" + line + ")");
            return;
        }
        String collection = tokens.elementAt(1);
        String name = tokens.elementAt(2);
        this.cidToUnicodes.put(collection, name);
    }

    private void parseUnicodeToUnicode(Vector<String> tokens, String fileName, int line) {
        if (tokens.size() != 3) {
            PDFError.error(-1, "Bad 'unicodeToUnicode' config file command (" + fileName + ":" + line + ")");
            return;
        }
        String font = tokens.elementAt(1);
        String file = tokens.elementAt(2);
        this.unicodeToUnicodes.put(font, file);
    }

    private void parseUnicodeMap(Vector<String> tokens, String fileName, int line) {
        if (tokens.size() != 3) {
            PDFError.error(-1, "Bad 'unicodeMap' config file command (" + fileName + ":" + line + ")");
            return;
        }
        String encodingName = tokens.elementAt(1);
        String name = tokens.elementAt(2);
        this.unicodeMaps.put(encodingName, name);
    }

    private void parseCMapDir(Vector<String> tokens, String fileName, int line) {
        if (tokens.size() != 3) {
            PDFError.error(-1, "Bad 'cMapDir' config file command (" + fileName + ":" + line + ")");
            return;
        }
        String collection = tokens.elementAt(1);
        String dir = tokens.elementAt(2);
        Vector<String> list = this.cMapDirs.get(collection);
        if (list == null) {
            list = new Vector<>();
            this.cMapDirs.put(collection, list);
        }
        list.add(dir);
    }

    private void parseToUnicodeDir(Vector<String> tokens, String fileName, int line) {
        if (tokens.size() != 2) {
            PDFError.error(-1, "Bad 'toUnicodeDir' config file command (" + fileName + ":" + line + ")");
        } else {
            this.toUnicodeDirs.add(tokens.elementAt(1));
        }
    }

    private void parsePSPaperSize(Vector<String> tokens, String fileName, int line) {
        if (tokens.size() == 2) {
            String tok = tokens.elementAt(1);
            if (!setPSPaperSize(tok)) {
                PDFError.error(-1, "Bad 'psPaperSize' config file command (" + fileName + ":" + line + ")");
                return;
            }
            return;
        }
        if (tokens.size() == 3) {
            try {
                String tok2 = tokens.get(1);
                this.psPaperWidth = Integer.parseInt(tok2);
                String tok3 = tokens.get(2);
                this.psPaperHeight = Integer.parseInt(tok3);
                this.psImageableLLY = 0;
                this.psImageableLLX = 0;
                this.psImageableURX = this.psPaperWidth;
                this.psImageableURY = this.psPaperHeight;
                return;
            } catch (NumberFormatException e) {
                PDFError.error(-1, "Bad 'psPaperSize' config file command (" + fileName + ":" + line + ")");
                return;
            }
        }
        PDFError.error(-1, "Bad 'psPaperSize' config file command (" + fileName + ":" + line + ")");
    }

    void parsePSImageableArea(Vector<String> tokens, String fileName, int line) {
        if (tokens.size() != 5) {
            PDFError.error(-1, "Bad 'psImageableArea' config file command (" + fileName + ":" + line + ")");
            return;
        }
        try {
            this.psImageableLLX = Integer.parseInt(tokens.elementAt(1));
            this.psImageableLLY = Integer.parseInt(tokens.elementAt(2));
            this.psImageableURX = Integer.parseInt(tokens.elementAt(3));
            this.psImageableURY = Integer.parseInt(tokens.elementAt(4));
        } catch (NumberFormatException e) {
            PDFError.error(-1, "Bad 'psImageableArea' config file command (" + fileName + ":" + line + ")");
        }
    }

    private void parsePSLevel(Vector<String> tokens, String fileName, int line) {
        if (tokens.size() != 2) {
            PDFError.error(-1, "Bad 'psLevel' config file command (" + fileName + ":" + line + ")");
            return;
        }
        String tok = tokens.elementAt(1);
        if (tok.equals("level1")) {
            this.psLevel = 1;
            return;
        }
        if (tok.equals("level1sep")) {
            this.psLevel = 2;
            return;
        }
        if (tok.equals("level2")) {
            this.psLevel = 3;
            return;
        }
        if (tok.equals("level2sep")) {
            this.psLevel = 4;
            return;
        }
        if (tok.equals("level3")) {
            this.psLevel = 5;
        } else if (tok.equals("level3Sep")) {
            this.psLevel = 6;
        } else {
            PDFError.error(-1, "Bad 'psLevel' config file command (" + fileName + ":" + line + ")");
        }
    }

    private void parsePSFile(Vector<String> tokens, String fileName, int line) {
        if (tokens.size() != 2) {
            PDFError.error(-1, "Bad 'psFile' config file command (" + fileName + ":" + line + ")");
        } else {
            this.psFile = tokens.elementAt(1);
        }
    }

    private void parsePSFont(Vector<String> tokens, String fileName, int line) {
        if (tokens.size() != 3) {
            PDFError.error(-1, "Bad 'psFont' config file command (" + fileName + ":" + line + ")");
        } else {
            PSFontParam param = new PSFontParam(tokens.elementAt(1), 0, tokens.elementAt(2), null);
            this.psFonts.put(param.pdfFontName, param);
        }
    }

    private void parsePSFont16(String cmdName, Vector<PSFontParam> fontList, Vector<String> tokens, String fileName, int line) {
        int wMode;
        if (tokens.size() != 5) {
            PDFError.error(-1, "Bad '" + cmdName + "' config file command (" + fileName + ":" + line + ")");
            return;
        }
        String tok = tokens.elementAt(2);
        if (tok.equals("H")) {
            wMode = 0;
        } else if (tok.equals("V")) {
            wMode = 1;
        } else {
            PDFError.error(-1, "Bad '" + cmdName + "' config file command (" + fileName + ":" + line + ")");
            return;
        }
        PSFontParam param = new PSFontParam(tokens.elementAt(1), wMode, tokens.elementAt(3), tokens.elementAt(4));
        fontList.add(param);
    }

    private void parseTextEncoding(Vector<String> tokens, String fileName, int line) {
        if (tokens.size() != 2) {
            PDFError.error(-1, "Bad 'textEncoding' config file command (" + fileName + ":" + line + ")");
        } else {
            this.textEncoding = tokens.elementAt(1);
        }
    }

    private void parseTextEOL(Vector<String> tokens, String fileName, int line) {
        if (tokens.size() != 2) {
            PDFError.error(-1, "Bad 'textEOL' config file command (" + fileName + ":" + line + ")");
            return;
        }
        String tok = tokens.elementAt(1);
        if (tok.equals("unix")) {
            this.textEOL = 1;
            return;
        }
        if (tok.equals("dos")) {
            this.textEOL = 2;
        } else if (tok.equals("mac")) {
            this.textEOL = 3;
        } else {
            PDFError.error(-1, "Bad 'textEOL' config file command (" + fileName + ":" + line + ")");
        }
    }

    private void parseFontDir(Vector<String> tokens, String fileName, int line) {
        if (tokens.size() != 2) {
            PDFError.error(-1, "Bad 'fontDir' config file command (" + fileName + ":" + line + ")");
        } else {
            this.fontDirs.add(tokens.elementAt(1));
        }
    }

    private boolean parseYesNo(String cmdName, boolean curVal, Vector<String> tokens, String fileName, int line) {
        if (tokens.size() != 2) {
            PDFError.error(-1, "Bad '" + cmdName + "' config file command (" + fileName + ":" + line + ")");
            return curVal;
        }
        String tok = tokens.elementAt(1);
        if (tok.equals("yes")) {
            return true;
        }
        if (tok.equals("no")) {
            return false;
        }
        PDFError.error(-1, "Bad '" + cmdName + "' config file command (" + fileName + ":" + line + ")");
        return curVal;
    }

    void setBaseDir(String dir) {
        this.baseDir = dir;
    }

    synchronized int getMacRomanCharCode(String charName) {
        return this.macRomanReverseMap.lookup(charName);
    }

    synchronized String getBaseDir() {
        return this.baseDir;
    }

    public synchronized int mapNameToUnicode(String charName) {
        return this.nameToUnicode.lookup(charName);
    }

    synchronized UnicodeMap getResidentUnicodeMap(String encodingName) {
        return this.residentUnicodeMaps.get(encodingName);
    }

    synchronized RandomAccessFile getUnicodeMapFile(String encodingName) {
        RandomAccessFile randomAccessFile;
        String fileName = this.unicodeMaps.get(encodingName);
        if (fileName == null) {
            randomAccessFile = null;
        } else {
            try {
                randomAccessFile = new RandomAccessFile(fileName, "r");
            } catch (FileNotFoundException e) {
                randomAccessFile = null;
            }
        }
        return randomAccessFile;
    }

    synchronized RandomAccessFile findCMapFile(String collection, String cMapName) {
        RandomAccessFile randomAccessFile;
        Vector<?> list = this.cMapDirs.get(collection);
        if (list == null) {
            randomAccessFile = null;
        } else {
            for (int i = 0; i < list.size(); i++) {
                File filePath = new File(list.elementAt(i), cMapName);
                String fileName = filePath.getPath();
                try {
                    randomAccessFile = new RandomAccessFile(fileName, "r");
                } catch (FileNotFoundException e) {
                }
            }
            randomAccessFile = null;
        }
        return randomAccessFile;
    }

    synchronized RandomAccessFile findToUnicodeFile(String name) {
        RandomAccessFile randomAccessFile;
        for (int i = 0; i < this.toUnicodeDirs.size(); i++) {
            File filePath = new File(this.toUnicodeDirs.elementAt(i), name);
            String fileName = filePath.getPath();
            try {
                randomAccessFile = new RandomAccessFile(fileName, "r");
            } catch (FileNotFoundException e) {
            }
        }
        randomAccessFile = null;
        return randomAccessFile;
    }

    synchronized String getPSFile() {
        return this.psFile;
    }

    synchronized int getPSPaperWidth() {
        return this.psPaperWidth;
    }

    synchronized int getPSPaperHeight() {
        return this.psPaperHeight;
    }

    synchronized int getPSImageableAreaLLX() {
        return this.psImageableLLX;
    }

    synchronized int getPSImageableAreaLLY() {
        return this.psImageableLLY;
    }

    synchronized int getPSImageableAreaURX() {
        return this.psImageableURX;
    }

    synchronized int getPSImageableAreaURY() {
        return this.psImageableURY;
    }

    synchronized boolean getPSCrop() {
        return this.psCrop;
    }

    synchronized boolean getPSExpandSmaller() {
        return this.psExpandSmaller;
    }

    synchronized boolean getPSShrinkLarger() {
        return this.psShrinkLarger;
    }

    synchronized boolean getPSCenter() {
        return this.psCenter;
    }

    synchronized boolean getPSDuplex() {
        return this.psDuplex;
    }

    synchronized int getPSLevel() {
        return this.psLevel;
    }

    synchronized PSFontParam getPSFont(String fontName) {
        return this.psFonts.get(fontName);
    }

    synchronized PSFontParam getPSFont16(String fontName, String collection, int wMode) {
        PSFontParam p;
        if (fontName != null) {
            for (int i = 0; i < this.psNamedFonts16.size(); i++) {
                p = this.psNamedFonts16.elementAt(i);
                if (!p.pdfFontName.equals(fontName) || p.wMode != wMode) {
                }
            }
        }
        if (collection != null) {
            for (int i2 = 0; i2 < this.psFonts16.size(); i2++) {
                p = this.psFonts16.elementAt(i2);
                if (!p.pdfFontName.equals(collection) || p.wMode != wMode) {
                }
            }
            p = null;
        } else {
            p = null;
        }
        return p;
    }

    synchronized boolean getPSEmbedType1() {
        return this.psEmbedType1;
    }

    synchronized boolean getPSEmbedTrueType() {
        return this.psEmbedTrueType;
    }

    synchronized boolean getPSEmbedCIDPostScript() {
        return this.psEmbedCIDPostScript;
    }

    synchronized boolean getPSEmbedCIDTrueType() {
        return this.psEmbedCIDTrueType;
    }

    synchronized boolean getPSPreload() {
        return this.psPreload;
    }

    synchronized boolean getPSOPI() {
        return this.psOPI;
    }

    synchronized boolean getPSASCIIHex() {
        return this.psASCIIHex;
    }

    synchronized String getTextEncodingName() {
        return this.textEncoding;
    }

    synchronized int getTextEOL() {
        return this.textEOL;
    }

    synchronized boolean getTextPageBreaks() {
        return this.textPageBreaks;
    }

    synchronized boolean getTextKeepTinyChars() {
        return this.textKeepTinyChars;
    }

    synchronized String findFontFile(String fontName, String[] exts) {
        String fileName;
        for (int i = 0; i < this.fontDirs.size(); i++) {
            String dir = this.fontDirs.elementAt(i);
            for (String str : exts) {
                File filePath = new File(dir, String.valueOf(fontName) + str);
                fileName = filePath.getPath();
                try {
                    RandomAccessFile f = new RandomAccessFile(fileName, "r");
                    try {
                        f.close();
                    } catch (IOException e) {
                    }
                } catch (FileNotFoundException e2) {
                }
            }
        }
        fileName = null;
        return fileName;
    }

    synchronized boolean getMapNumericCharNames() {
        return this.mapNumericCharNames;
    }

    synchronized boolean getMapUnknownCharNames() {
        return this.mapUnknownCharNames;
    }

    synchronized boolean getPrintCommands() {
        return this.printCommands;
    }

    synchronized boolean getErrQuiet() {
        return this.errQuiet;
    }

    synchronized void addToCache(CharCodeToUnicode ctu) {
        this.cidToUnicodeCache.add(ctu);
    }

    synchronized CharCodeToUnicode getCIDToUnicode(String collection, PDFRef ref) {
        CharCodeToUnicode ctu;
        ctu = this.cidToUnicodeCache.getCharCodeToUnicode(collection, ref);
        if (ctu == null && collection != null && (ctu = this.cidToUnicodeCache.getCharCodeToUnicode(collection, ref)) == null) {
            if (collection.equals("Adobe-CNS1")) {
                ctu = CidToUnicodeTableC1.getCidToUnicodeTable(collection);
                if (ctu != null) {
                    this.cidToUnicodeCache.add(ctu);
                }
            } else if (collection.equals("Adobe-GB1")) {
                ctu = CidToUnicodeTableG1.getCidToUnicodeTable(collection);
                if (ctu != null) {
                    this.cidToUnicodeCache.add(ctu);
                }
            } else if (collection.equals("Adobe-Japan1")) {
                ctu = CidToUnicodeTableJ1.getCidToUnicodeTable(collection);
                if (ctu != null) {
                    this.cidToUnicodeCache.add(ctu);
                }
            } else if (collection.equals("Adobe-Korea1") && (ctu = CidToUnicodeTableK1.getCidToUnicodeTable(collection)) != null) {
                this.cidToUnicodeCache.add(ctu);
            }
        }
        return ctu;
    }

    synchronized CharCodeToUnicode getUnicodeToUnicode(String fontName) {
        CharCodeToUnicode ctu;
        String fileName = null;
        Enumeration<String> e = this.unicodeToUnicodes.keys();
        while (e.hasMoreElements()) {
            String fontPattern = e.nextElement();
            if (fontName.indexOf(fontPattern) >= 0) {
                fileName = this.unicodeToUnicodes.get(fontPattern);
                break;
            }
        }
        if (fileName != null) {
            ctu = this.unicodeToUnicodeCache.getCharCodeToUnicode(fileName, null);
            if (ctu == null && (ctu = CharCodeToUnicode.parseUnicodeToUnicode(fileName)) != null) {
                this.unicodeToUnicodeCache.add(ctu);
            }
        } else {
            ctu = null;
        }
        return ctu;
    }

    synchronized UnicodeMap getUnicodeMap(String encodingName) {
        return getUnicodeMap2(encodingName);
    }

    private UnicodeMap getUnicodeMap2(String encodingName) {
        UnicodeMap map = getResidentUnicodeMap(encodingName);
        if (map == null) {
            return this.unicodeMapCache.getUnicodeMap(encodingName);
        }
        return map;
    }

    synchronized CMap getCMap(String collection, String cMapName) {
        return this.cMapCache.getCMap(collection, cMapName);
    }

    synchronized UnicodeMap getTextEncoding() {
        return getUnicodeMap2(this.textEncoding);
    }

    synchronized void setPSFile(String file) {
        this.psFile = file;
    }

    synchronized boolean setPSPaperSize(String size) {
        boolean z = false;
        synchronized (this) {
            if (size.equals("match")) {
                this.psPaperHeight = -1;
                this.psPaperWidth = -1;
            } else if (size.equals("letter")) {
                this.psPaperWidth = 612;
                this.psPaperHeight = 792;
            } else if (size.equals("legal")) {
                this.psPaperWidth = 612;
                this.psPaperHeight = 1008;
            } else if (size.equals("A4")) {
                this.psPaperWidth = 595;
                this.psPaperHeight = 842;
            } else if (size.equals("A3")) {
                this.psPaperWidth = 842;
                this.psPaperHeight = 1190;
            }
            this.psImageableLLY = 0;
            this.psImageableLLX = 0;
            this.psImageableURX = this.psPaperWidth;
            this.psImageableURY = this.psPaperHeight;
            z = true;
        }
        return z;
    }

    synchronized void setPSPaperWidth(int width) {
        this.psPaperWidth = width;
        this.psImageableLLX = 0;
        this.psImageableURX = this.psPaperWidth;
    }

    synchronized void setPSPaperHeight(int height) {
        this.psPaperHeight = height;
        this.psImageableLLY = 0;
        this.psImageableURY = this.psPaperHeight;
    }

    synchronized void setPSImageableArea(int llx, int lly, int urx, int ury) {
        this.psImageableLLX = llx;
        this.psImageableLLY = lly;
        this.psImageableURX = urx;
        this.psImageableURY = ury;
    }

    synchronized void setPSCrop(boolean crop) {
        this.psCrop = crop;
    }

    synchronized void setPSExpandSmaller(boolean expand) {
        this.psExpandSmaller = expand;
    }

    synchronized void setPSShrinkLarger(boolean shrink) {
        this.psShrinkLarger = shrink;
    }

    synchronized void setPSCenter(boolean center) {
        this.psCenter = center;
    }

    synchronized void setPSDuplex(boolean duplex) {
        this.psDuplex = duplex;
    }

    synchronized void setPSLevel(int level) {
        this.psLevel = level;
    }

    synchronized void setPSEmbedType1(boolean embed) {
        this.psEmbedType1 = embed;
    }

    synchronized void setPSEmbedTrueType(boolean embed) {
        this.psEmbedTrueType = embed;
    }

    synchronized void setPSEmbedCIDPostScript(boolean embed) {
        this.psEmbedCIDPostScript = embed;
    }

    synchronized void setPSEmbedCIDTrueType(boolean embed) {
        this.psEmbedCIDTrueType = embed;
    }

    synchronized void setPSPreload(boolean preload) {
        this.psPreload = preload;
    }

    synchronized void setPSOPI(boolean opi) {
        this.psOPI = opi;
    }

    synchronized void setPSASCIIHex(boolean hex) {
        this.psASCIIHex = hex;
    }

    synchronized void setTextEncoding(String encodingName) {
        this.textEncoding = encodingName;
    }

    synchronized boolean setTextEOL(String s) {
        boolean z = true;
        synchronized (this) {
            if (s.equals("unix")) {
                this.textEOL = 1;
            } else if (s.equals("dos")) {
                this.textEOL = 2;
            } else if (s.equals("mac")) {
                this.textEOL = 3;
            } else {
                z = false;
            }
        }
        return z;
    }

    synchronized void setTextPageBreaks(boolean pageBreaks) {
        this.textPageBreaks = pageBreaks;
    }

    synchronized void setTextKeepTinyChars(boolean keep) {
        this.textKeepTinyChars = keep;
    }

    synchronized void setMapNumericCharNames(boolean map) {
        this.mapNumericCharNames = map;
    }

    synchronized void setMapUnknownCharNames(boolean map) {
        this.mapUnknownCharNames = map;
    }

    synchronized void setPrintCommands(boolean printCommandsA) {
        this.printCommands = printCommandsA;
    }

    synchronized void setErrQuiet(boolean errQuietA) {
        this.errQuiet = errQuietA;
    }
}
