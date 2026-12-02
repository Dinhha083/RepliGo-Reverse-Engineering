package com.cerience.reader.pdf;

import com.cerience.reader.app.Account;
import org.apache.commons.lang.StringUtils;

/* JADX INFO: loaded from: classes.dex */
class StandardSecurityHandler extends SecurityHandler {
    private int encAlgorithm;
    private int encRevision;
    private int encVersion;
    private boolean encryptMetadata;
    private String fileID;
    private byte[] fileKey;
    private int fileKeyLength;

    /* JADX INFO: renamed from: ok */
    private boolean f153ok;
    private String ownerKey;
    private boolean ownerPasswordOk;
    private int permFlags;
    private String userKey;

    private static class StandardAuthData {
        String ownerPassword;
        String userPassword;

        StandardAuthData(String ownerPasswordA, String userPasswordA) {
            this.ownerPassword = ownerPasswordA;
            this.userPassword = userPasswordA;
        }
    }

    StandardSecurityHandler(PDFDoc docA, Object encryptDictA) {
        super(docA);
        this.fileKey = new byte[16];
        this.f153ok = false;
        this.fileID = null;
        this.ownerKey = null;
        this.userKey = null;
        Object versionObj = ((PDFDict) encryptDictA).lookup("/V");
        Object revisionObj = ((PDFDict) encryptDictA).lookup("/R");
        Object lengthObj = ((PDFDict) encryptDictA).lookup("/Length");
        Object ownerKeyObj = ((PDFDict) encryptDictA).lookup("/O");
        Object userKeyObj = ((PDFDict) encryptDictA).lookup("/U");
        Object permObj = ((PDFDict) encryptDictA).lookup("/P");
        Object fileIDObj = this.doc.getXRef().getTrailerDict().lookup("/ID");
        if ((versionObj instanceof Integer) && (revisionObj instanceof Integer) && (ownerKeyObj instanceof PDFString) && ((PDFString) ownerKeyObj).getString().length() == 32 && (userKeyObj instanceof PDFString) && ((PDFString) userKeyObj).getString().length() == 32 && (permObj instanceof Integer)) {
            this.encVersion = ((Integer) versionObj).intValue();
            this.encRevision = ((Integer) revisionObj).intValue();
            this.encAlgorithm = 0;
            if (this.encRevision == 2 || !(lengthObj instanceof Integer)) {
                this.fileKeyLength = 5;
            } else {
                this.fileKeyLength = ((Integer) lengthObj).intValue() / 8;
            }
            this.encryptMetadata = true;
            if (this.encVersion == 4 && this.encRevision == 4) {
                Object cryptFiltersObj = ((PDFDict) encryptDictA).lookup("/CF");
                Object streamFilterObj = ((PDFDict) encryptDictA).lookup("/StmF");
                Object stringFilterObj = ((PDFDict) encryptDictA).lookup("/StrF");
                if ((cryptFiltersObj instanceof PDFDict) && (streamFilterObj instanceof String) && ((String) streamFilterObj).startsWith(Account.DIR_ROOT) && (stringFilterObj instanceof String) && ((String) stringFilterObj).startsWith(Account.DIR_ROOT) && streamFilterObj == stringFilterObj) {
                    if (streamFilterObj == "/Identity") {
                        this.encRevision = -1;
                        this.encVersion = -1;
                    } else {
                        Object cryptFilterObj = ((PDFDict) cryptFiltersObj).lookup((String) streamFilterObj);
                        if (cryptFilterObj instanceof PDFDict) {
                            Object cfmObj = ((PDFDict) cryptFilterObj).lookup("/CFM");
                            if (cfmObj == "/V2") {
                                this.encVersion = 2;
                                this.encRevision = 3;
                                Object cfLengthObj = ((PDFDict) cryptFilterObj).lookup("/Length");
                                if (cfLengthObj instanceof Integer) {
                                    this.fileKeyLength = ((Integer) cfLengthObj).intValue();
                                }
                            } else if (cfmObj == "/AESV2") {
                                this.encVersion = 2;
                                this.encRevision = 3;
                                this.encAlgorithm = 1;
                                Object cfLengthObj2 = ((PDFDict) cryptFilterObj).lookup("/Length");
                                if (cfLengthObj2 instanceof Integer) {
                                    this.fileKeyLength = ((Integer) cfLengthObj2).intValue();
                                }
                            }
                        }
                    }
                }
                Object encryptMetadataObj = ((PDFDict) encryptDictA).lookup("/EncryptMetadata");
                if (encryptMetadataObj instanceof Boolean) {
                    this.encryptMetadata = ((Boolean) encryptMetadataObj).booleanValue();
                }
            }
            this.permFlags = ((Integer) permObj).intValue();
            this.ownerKey = ((PDFString) ownerKeyObj).getString();
            this.userKey = ((PDFString) userKeyObj).getString();
            if (this.encVersion >= 1 && this.encVersion <= 2 && this.encRevision >= 2 && this.encRevision <= 3) {
                if (fileIDObj instanceof PDFArray) {
                    Object fileIDObj1 = ((PDFArray) fileIDObj).get(0);
                    if (fileIDObj1 instanceof PDFString) {
                        this.fileID = ((PDFString) fileIDObj1).getString();
                    } else {
                        this.fileID = StringUtils.EMPTY;
                    }
                } else {
                    this.fileID = StringUtils.EMPTY;
                }
                this.f153ok = true;
            } else if (this.encVersion != -1 || this.encRevision != -1) {
                PDFError.error(-1, "Unsupported version/revision (" + this.encVersion + Account.DIR_ROOT + this.encRevision + ") of Standard security handler");
            }
        } else {
            PDFError.nonStandardSecurityHandler = true;
            PDFError.error(-1, "Weird encryption info");
        }
        if (this.fileKeyLength > 16) {
            this.fileKeyLength = 16;
        }
    }

    @Override // com.cerience.reader.pdf.SecurityHandler
    boolean isUnencrypted() {
        return this.encVersion == -1 && this.encRevision == -1;
    }

    @Override // com.cerience.reader.pdf.SecurityHandler
    Object makeAuthData(String ownerPassword, String userPassword) {
        return new StandardAuthData(ownerPassword, userPassword);
    }

    @Override // com.cerience.reader.pdf.SecurityHandler
    Object getAuthData() {
        return null;
    }

    @Override // com.cerience.reader.pdf.SecurityHandler
    void freeAuthData(Object authData) {
    }

    @Override // com.cerience.reader.pdf.SecurityHandler
    boolean authorize(Object authData) {
        String ownerPassword;
        String userPassword;
        if (!this.f153ok) {
            return false;
        }
        if (authData != null) {
            ownerPassword = ((StandardAuthData) authData).ownerPassword;
            userPassword = ((StandardAuthData) authData).userPassword;
        } else {
            ownerPassword = null;
            userPassword = null;
        }
        int result = Decrypt.makeFileKey(this.encVersion, this.encRevision, this.fileKeyLength, this.ownerKey, this.userKey, this.permFlags, this.fileID, ownerPassword, userPassword, this.fileKey, this.encryptMetadata);
        this.ownerPasswordOk = result == 1;
        return result != 3;
    }

    @Override // com.cerience.reader.pdf.SecurityHandler
    int getPermissionFlags() {
        return this.permFlags;
    }

    @Override // com.cerience.reader.pdf.SecurityHandler
    boolean getOwnerPasswordOk() {
        return this.ownerPasswordOk;
    }

    @Override // com.cerience.reader.pdf.SecurityHandler
    byte[] getFileKey() {
        return this.fileKey;
    }

    @Override // com.cerience.reader.pdf.SecurityHandler
    int getFileKeyLength() {
        return this.fileKeyLength;
    }

    @Override // com.cerience.reader.pdf.SecurityHandler
    int getEncVersion() {
        return this.encVersion;
    }

    @Override // com.cerience.reader.pdf.SecurityHandler
    int getEncAlgorithm() {
        return this.encAlgorithm;
    }
}
