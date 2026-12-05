.class public Lcom/cerience/reader/app/BlockImageViewer;
.super Ljava/lang/Object;
.source "BlockImageViewer.java"

.method public static show(Landroid/content/Context;Lcom/cerience/reader/pdf/CpdfRender;Lcom/cerience/reader/blocker/BlockObj;I)Z
    .locals 24
    .param p0, "context"    # Landroid/content/Context;
    .param p1, "renderer"    # Lcom/cerience/reader/pdf/CpdfRender;
    .param p2, "block"    # Lcom/cerience/reader/blocker/BlockObj;
    .param p3, "pageNum"    # I

    :viewer_safe_start

    move-object/from16 v1, p1
    move-object/from16 v3, p2
    move/from16 v2, p3
    invoke-virtual {v1, v2}, Lcom/cerience/reader/pdf/CpdfRender;->getPageBitmapForViewer(I)Landroid/graphics/Bitmap;
    move-result-object v0
    if-eqz v0, :viewer_fail

    iget v4, v3, Lcom/cerience/reader/blocker/BlockObj;->xBegin:I
    iget v5, v3, Lcom/cerience/reader/blocker/BlockObj;->yBegin:I
    invoke-virtual {v1, v4, v5, v2}, Lcom/cerience/reader/pdf/CpdfRender;->cvtScaledUserToDev(III)Lcom/cerience/reader/render/XYPoint;
    move-result-object v8
    iget v6, v3, Lcom/cerience/reader/blocker/BlockObj;->xEnd:I
    iget v7, v3, Lcom/cerience/reader/blocker/BlockObj;->yEnd:I
    invoke-virtual {v1, v6, v7, v2}, Lcom/cerience/reader/pdf/CpdfRender;->cvtScaledUserToDev(III)Lcom/cerience/reader/render/XYPoint;
    move-result-object v9

    iget v10, v8, Lcom/cerience/reader/render/XYPoint;->x:I
    iget v11, v9, Lcom/cerience/reader/render/XYPoint;->x:I
    invoke-static {v10, v11}, Ljava/lang/Math;->min(II)I
    move-result v14
    invoke-static {v10, v11}, Ljava/lang/Math;->max(II)I
    move-result v15
    iget v12, v8, Lcom/cerience/reader/render/XYPoint;->y:I
    iget v13, v9, Lcom/cerience/reader/render/XYPoint;->y:I
    invoke-static {v12, v13}, Ljava/lang/Math;->min(II)I
    move-result v16
    invoke-static {v12, v13}, Ljava/lang/Math;->max(II)I
    move-result v17

    invoke-virtual {v0}, Landroid/graphics/Bitmap;->getWidth()I
    move-result v18
    invoke-virtual {v0}, Landroid/graphics/Bitmap;->getHeight()I
    move-result v19

    const/4 v1, 0x0
    invoke-static {v1, v14}, Ljava/lang/Math;->max(II)I
    move-result v14
    move/from16 v2, v16
    invoke-static {v1, v2}, Ljava/lang/Math;->max(II)I
    move-result v16
    move/from16 v1, v18
    invoke-static {v15, v1}, Ljava/lang/Math;->min(II)I
    move-result v15
    move/from16 v1, v19
    move/from16 v2, v17
    invoke-static {v2, v1}, Ljava/lang/Math;->min(II)I
    move-result v17

    sub-int v20, v15, v14
    sub-int v21, v17, v16
    if-lez v20, :viewer_fail
    if-lez v21, :viewer_fail
    move v1, v14
    move/from16 v2, v16
    move/from16 v3, v20
    move/from16 v4, v21
    :try_start_crop
    invoke-static {v0, v1, v2, v3, v4}, Landroid/graphics/Bitmap;->createBitmap(Landroid/graphics/Bitmap;IIII)Landroid/graphics/Bitmap;
    move-result-object v0
    :try_end_crop
    .catch Ljava/lang/IllegalArgumentException; {:try_start_crop .. :try_end_crop} :viewer_crop_error
    goto :viewer_crop_done

    :viewer_crop_error
    move-exception v22
    goto :viewer_fail

    :viewer_crop_done
    new-instance v1, Ljava/io/ByteArrayOutputStream;
    invoke-direct {v1}, Ljava/io/ByteArrayOutputStream;-><init>()V
    sget-object v2, Landroid/graphics/Bitmap$CompressFormat;->PNG:Landroid/graphics/Bitmap$CompressFormat;
    const/16 v3, 0x64
    invoke-virtual {v0, v2, v3, v1}, Landroid/graphics/Bitmap;->compress(Landroid/graphics/Bitmap$CompressFormat;ILjava/io/OutputStream;)Z
    invoke-virtual {v1}, Ljava/io/ByteArrayOutputStream;->toByteArray()[B
    move-result-object v2
    const/4 v3, 0x2
    invoke-static {v2, v3}, Landroid/util/Base64;->encodeToString([BI)Ljava/lang/String;
    move-result-object v2

    new-instance v3, Ljava/lang/StringBuilder;
    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V
    const-string v4, "<html><head><meta name='viewport' content='width=device-width, initial-scale=1, maximum-scale=8, user-scalable=yes'><style>html,body{margin:0;padding:0;background:#111;width:100%;height:100%;}img{width:100%;height:auto;display:block;}</style></head><body><img src='data:image/png;base64,"
    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v3
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v3
    const-string v4, "'></body></html>"
    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;
    move-result-object v3
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;
    move-result-object v4

    new-instance v5, Landroid/webkit/WebView;
    move-object/from16 v6, p0
    invoke-direct {v5, v6}, Landroid/webkit/WebView;-><init>(Landroid/content/Context;)V
    invoke-virtual {v5}, Landroid/webkit/WebView;->getSettings()Landroid/webkit/WebSettings;
    move-result-object v7
    const/4 v8, 0x1
    invoke-virtual {v7, v8}, Landroid/webkit/WebSettings;->setSupportZoom(Z)V
    invoke-virtual {v7, v8}, Landroid/webkit/WebSettings;->setBuiltInZoomControls(Z)V
    invoke-virtual {v7, v8}, Landroid/webkit/WebSettings;->setDisplayZoomControls(Z)V
    const/4 v8, 0x0
    invoke-virtual {v7, v8}, Landroid/webkit/WebSettings;->setJavaScriptEnabled(Z)V

    move-object v9, v5
    const/4 v10, 0x0
    move-object v11, v4
    const-string v12, "text/html"
    const-string v13, "UTF-8"
    const/4 v14, 0x0
    invoke-virtual/range {v9 .. v14}, Landroid/webkit/WebView;->loadDataWithBaseURL(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    new-instance v15, Landroid/app/AlertDialog$Builder;
    move-object/from16 v14, p0
    invoke-direct {v15, v14}, Landroid/app/AlertDialog$Builder;-><init>(Landroid/content/Context;)V
    const-string v14, "Image / Table"
    invoke-virtual {v15, v14}, Landroid/app/AlertDialog$Builder;->setTitle(Ljava/lang/CharSequence;)Landroid/app/AlertDialog$Builder;
    move-result-object v15
    invoke-virtual {v15, v5}, Landroid/app/AlertDialog$Builder;->setView(Landroid/view/View;)Landroid/app/AlertDialog$Builder;
    move-result-object v15
    const-string v14, "Close"
    const/4 v13, 0x0
    invoke-virtual {v15, v14, v13}, Landroid/app/AlertDialog$Builder;->setPositiveButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;
    move-result-object v15
    invoke-virtual {v15}, Landroid/app/AlertDialog$Builder;->create()Landroid/app/AlertDialog;
    move-result-object v15
    invoke-virtual {v15}, Landroid/app/AlertDialog;->show()V
    invoke-virtual {v15}, Landroid/app/AlertDialog;->getWindow()Landroid/view/Window;
    move-result-object v14
    if-eqz v14, :viewer_success
    const/4 v13, -0x1
    invoke-virtual {v14, v13, v13}, Landroid/view/Window;->setLayout(II)V

    :viewer_success
    const/4 v0, 0x1
    return v0

    :viewer_fail
    const/4 v0, 0x0
    return v0
:viewer_safe_end
    .catch Ljava/lang/Throwable; {:viewer_safe_start .. :viewer_safe_end} :viewer_safe_error

    :viewer_safe_error
    move-exception v0
    const/4 v0, 0x0
    return v0
.end method

.method public static showReflow(Landroid/content/Context;Lcom/cerience/reader/pdf/CpdfRender;Lcom/cerience/reader/blocker/ReflowBlockObj;I)Z
    .locals 10
    .param p0, "context"    # Landroid/content/Context;
    .param p1, "renderer"    # Lcom/cerience/reader/pdf/CpdfRender;
    .param p2, "reflowBlock"    # Lcom/cerience/reader/blocker/ReflowBlockObj;
    .param p3, "pageNum"    # I

    # Rebuild a source-coordinate BlockObj from the original image/path collections.
    new-instance v0, Lcom/cerience/reader/blocker/BlockObj;
    const/4 v1, 0x0
    const/4 v2, 0x0
    const/4 v3, 0x0
    const/4 v4, 0x0
    const/4 v5, 0x0
    const/4 v6, 0x0
    iget v7, p2, Lcom/cerience/reader/blocker/ReflowBlockObj;->type:I
    const/4 v8, 0x0
    const/4 v9, 0x0
    invoke-direct/range {v0 .. v9}, Lcom/cerience/reader/blocker/BlockObj;-><init>(IIIIIIIII)V

    iget-object v1, p2, Lcom/cerience/reader/blocker/ReflowBlockObj;->objs:Ljava/util/Vector;
    if-eqz v1, :reflow_viewer_fail
    invoke-virtual {v1}, Ljava/util/Vector;->elements()Ljava/util/Enumeration;
    move-result-object v2
    :reflow_viewer_loop
    invoke-interface {v2}, Ljava/util/Enumeration;->hasMoreElements()Z
    move-result v3
    if-eqz v3, :reflow_viewer_check
    invoke-interface {v2}, Ljava/util/Enumeration;->nextElement()Ljava/lang/Object;
    move-result-object v4
    instance-of v5, v4, Lcom/cerience/reader/blocker/ImageColl;
    if-eqz v5, :reflow_viewer_path
    check-cast v4, Lcom/cerience/reader/blocker/ImageColl;
    invoke-virtual {v0, v4}, Lcom/cerience/reader/blocker/BlockObj;->AddImageColl(Lcom/cerience/reader/blocker/ImageColl;)V
    goto :reflow_viewer_loop

    :reflow_viewer_path
    instance-of v5, v4, Lcom/cerience/reader/blocker/PathColl;
    if-eqz v5, :reflow_viewer_text
    check-cast v4, Lcom/cerience/reader/blocker/PathColl;
    invoke-virtual {v0, v4}, Lcom/cerience/reader/blocker/BlockObj;->AddPathColl(Lcom/cerience/reader/blocker/PathColl;)V
    goto :reflow_viewer_loop

    :reflow_viewer_text
    instance-of v5, v4, Lcom/cerience/reader/blocker/TextLineObj;
    if-eqz v5, :reflow_viewer_loop
    check-cast v4, Lcom/cerience/reader/blocker/TextLineObj;
    invoke-virtual {v0, v4}, Lcom/cerience/reader/blocker/BlockObj;->AddTextLine(Lcom/cerience/reader/blocker/TextLineObj;)V
    goto :reflow_viewer_loop

    :reflow_viewer_check
    iget-object v1, v0, Lcom/cerience/reader/blocker/BlockObj;->objs:Ljava/util/Vector;
    invoke-virtual {v1}, Ljava/util/Vector;->isEmpty()Z
    move-result v1
    if-eqz v1, :reflow_viewer_fail
    invoke-static {p0, p1, v0, p3}, Lcom/cerience/reader/app/BlockImageViewer;->show(Landroid/content/Context;Lcom/cerience/reader/pdf/CpdfRender;Lcom/cerience/reader/blocker/BlockObj;I)Z
    move-result v1
    return v1

    :reflow_viewer_fail
    const/4 v1, 0x0
    return v1
.end method

