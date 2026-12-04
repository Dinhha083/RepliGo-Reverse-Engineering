.class public Lcom/cerience/reader/app/BlockImageViewer;
.super Ljava/lang/Object;
.source "BlockImageViewer.java"

# Opens the selected PDF graphic/table crop in a pinch-zoomable WebView dialog.
.method public static show(Landroid/content/Context;Lcom/cerience/reader/pdf/CpdfRender;Lcom/cerience/reader/blocker/BlockObj;I)Z
    .locals 24
    .param p0, "context"    # Landroid/content/Context;
    .param p1, "renderer"    # Lcom/cerience/reader/pdf/CpdfRender;
    .param p2, "block"    # Lcom/cerience/reader/blocker/BlockObj;
    .param p3, "pageNum"    # I

    invoke-virtual/range {p1 .. p3}, Lcom/cerience/reader/pdf/CpdfRender;->getPageBitmap(I)Landroid/graphics/Bitmap;
    move-result-object v0
    if-eqz v0, :viewer_fail

    iget v1, p2, Lcom/cerience/reader/blocker/BlockObj;->xBegin:I
    iget v2, p2, Lcom/cerience/reader/blocker/BlockObj;->yBegin:I
    invoke-virtual {p1, v1, v2, p3}, Lcom/cerience/reader/pdf/CpdfRender;->cvtScaledUserToDev(III)Lcom/cerience/reader/render/XYPoint;
    move-result-object v3

    iget v1, p2, Lcom/cerience/reader/blocker/BlockObj;->xEnd:I
    iget v2, p2, Lcom/cerience/reader/blocker/BlockObj;->yEnd:I
    invoke-virtual {p1, v1, v2, p3}, Lcom/cerience/reader/pdf/CpdfRender;->cvtScaledUserToDev(III)Lcom/cerience/reader/render/XYPoint;
    move-result-object v4

    invoke-virtual {v0}, Landroid/graphics/Bitmap;->getWidth()I
    move-result v5
    invoke-virtual {v0}, Landroid/graphics/Bitmap;->getHeight()I
    move-result v6

    iget v7, v3, Lcom/cerience/reader/render/XYPoint;->x:I
    iget v8, v4, Lcom/cerience/reader/render/XYPoint;->x:I
    invoke-static {v7, v8}, Ljava/lang/Math;->min(II)I
    move-result v9
    invoke-static {v7, v8}, Ljava/lang/Math;->max(II)I
    move-result v10

    iget v7, v3, Lcom/cerience/reader/render/XYPoint;->y:I
    iget v8, v4, Lcom/cerience/reader/render/XYPoint;->y:I
    invoke-static {v7, v8}, Ljava/lang/Math;->min(II)I
    move-result v11
    invoke-static {v7, v8}, Ljava/lang/Math;->max(II)I
    move-result v12

    const/4 v7, 0x0
    invoke-static {v7, v9}, Ljava/lang/Math;->max(II)I
    move-result v9
    invoke-static {v7, v11}, Ljava/lang/Math;->max(II)I
    move-result v11
    invoke-static {v5, v10}, Ljava/lang/Math;->min(II)I
    move-result v10
    invoke-static {v6, v12}, Ljava/lang/Math;->min(II)I
    move-result v12

    sub-int v13, v10, v9
    sub-int v14, v12, v11
    if-lez v13, :viewer_bitmap_ready
    if-lez v14, :viewer_bitmap_ready

    :try_start_crop
    invoke-static {v0, v9, v11, v13, v14}, Landroid/graphics/Bitmap;->createBitmap(Landroid/graphics/Bitmap;IIII)Landroid/graphics/Bitmap;
    move-result-object v0
    :try_end_crop
    .catch Ljava/lang/IllegalArgumentException; {:try_start_crop .. :try_end_crop} :viewer_bitmap_ready

    :viewer_bitmap_ready
    new-instance v15, Ljava/io/ByteArrayOutputStream;
    invoke-direct {v15}, Ljava/io/ByteArrayOutputStream;-><init>()V

    sget-object v16, Landroid/graphics/Bitmap$CompressFormat;->PNG:Landroid/graphics/Bitmap$CompressFormat;
    const/16 v17, 0x64
    invoke-virtual/range {v0 .. v17}, Landroid/graphics/Bitmap;->compress(Landroid/graphics/Bitmap$CompressFormat;ILjava/io/OutputStream;)Z

    invoke-virtual {v15}, Ljava/io/ByteArrayOutputStream;->toByteArray()[B
    move-result-object v16
    const/4 v17, 0x2
    invoke-static/range {v16 .. v17}, Landroid/util/Base64;->encodeToString([BI)Ljava/lang/String;
    move-result-object v18

    new-instance v19, Ljava/lang/StringBuilder;
    invoke-direct/range {v19 .. v19}, Ljava/lang/StringBuilder;-><init>()V
    const-string v20, "<html><head><meta name='viewport' content='width=device-width, initial-scale=1, maximum-scale=8, user-scalable=yes'><style>html,body{margin:0;padding:0;background:#111;width:100%;height:100%;}img{width:100%;height:auto;display:block;}</style></head><body><img src='data:image/png;base64,"
    invoke-virtual {v19, v20}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v19
    move-object/from16 v0, v19
    move-object/from16 v1, v18
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v19
    const-string v20, "'></body></html>"
    invoke-virtual {v19, v20}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v19
    invoke-virtual/range {v19 .. v19}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
    move-result-object v20

    new-instance v21, Landroid/webkit/WebView;
    move-object/from16 v0, v21
    move-object/from16 v1, p0
    invoke-direct {v0, v1}, Landroid/webkit/WebView;-><init>(Landroid/content/Context;)V

    invoke-virtual/range {v21 .. v21}, Landroid/webkit/WebView;->getSettings()Landroid/webkit/WebSettings;
    move-result-object v22
    const/4 v23, 0x1
    invoke-virtual/range {v22 .. v23}, Landroid/webkit/WebSettings;->setSupportZoom(Z)V
    invoke-virtual/range {v22 .. v23}, Landroid/webkit/WebSettings;->setBuiltInZoomControls(Z)V
    invoke-virtual/range {v22 .. v23}, Landroid/webkit/WebSettings;->setDisplayZoomControls(Z)V
    const/4 v23, 0x0
    invoke-virtual/range {v22 .. v23}, Landroid/webkit/WebSettings;->setJavaScriptEnabled(Z)V

    const/4 v22, 0x0
    const-string v23, "text/html"
    const-string v1, "UTF-8"
    const/4 v2, 0x0
    invoke-virtual/range {v21 .. v23}, Landroid/webkit/WebView;->loadDataWithBaseURL(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    new-instance v22, Landroid/app/AlertDialog$Builder;
    move-object/from16 v0, v22
    move-object/from16 v1, p0
    invoke-direct {v0, v1}, Landroid/app/AlertDialog$Builder;-><init>(Landroid/content/Context;)V
    const-string v23, "Image / Table"
    invoke-virtual/range {v22 .. v23}, Landroid/app/AlertDialog$Builder;->setTitle(Ljava/lang/CharSequence;)Landroid/app/AlertDialog$Builder;
    move-result-object v22
    move-object/from16 v0, v22
    move-object/from16 v1, v21
    invoke-virtual {v0, v1}, Landroid/app/AlertDialog$Builder;->setView(Landroid/view/View;)Landroid/app/AlertDialog$Builder;
    move-result-object v22
    const-string v23, "Close"
    const/4 v1, 0x0
    invoke-virtual/range {v22 .. v23}, Landroid/app/AlertDialog$Builder;->setPositiveButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;
    move-result-object v22
    invoke-virtual/range {v22 .. v22}, Landroid/app/AlertDialog$Builder;->create()Landroid/app/AlertDialog;
    move-result-object v22
    invoke-virtual/range {v22 .. v22}, Landroid/app/AlertDialog;->show()V
    invoke-virtual/range {v22 .. v22}, Landroid/app/AlertDialog;->getWindow()Landroid/view/Window;
    move-result-object v23
    if-eqz v23, :viewer_success
    const/4 v1, -0x1
    invoke-virtual {v23, v1, v1}, Landroid/view/Window;->setLayout(II)V

    :viewer_success
    const/4 v0, 0x1
    return v0

    :viewer_fail
    const/4 v0, 0x0
    return v0
.end method
