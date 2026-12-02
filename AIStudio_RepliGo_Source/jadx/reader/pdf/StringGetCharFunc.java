package com.cerience.reader.pdf;

/* JADX INFO: loaded from: classes.dex */
class StringGetCharFunc extends GetCharFunc {
    private int idx = 0;

    /* JADX INFO: renamed from: s */
    private String f156s;

    StringGetCharFunc(String sA) {
        this.f156s = sA;
    }

    @Override // com.cerience.reader.pdf.GetCharFunc
    int getChar() {
        if (this.idx >= this.f156s.length()) {
            return -1;
        }
        String str = this.f156s;
        int i = this.idx;
        this.idx = i + 1;
        return str.charAt(i);
    }
}
