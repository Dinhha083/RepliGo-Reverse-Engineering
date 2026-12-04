.class public Lcom/cerience/reader/blocker/ReflowBlockObj;
.super Ljava/lang/Object;
.source "ReflowBlockObj.java"


# instance fields
.field public backgroundColor:I

.field public objs:Ljava/util/Vector;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/Vector",
            "<",
            "Ljava/lang/Object;",
            ">;"
        }
    .end annotation
.end field

.field public scaleDenominator:I

.field public scaleNumerator:I

.field public translateX:I

.field public translateY:I

.field public type:I

.field public xBegin:I

.field public xEnd:I

.field public yBegin:I

.field public yEnd:I


# direct methods
.method public constructor <init>(II)V
    .locals 5
    .param p1, "backgroundColorA"    # I
    .param p2, "typeA"    # I

    .prologue
    const/4 v4, 0x1

    const/4 v3, 0x0

    .line 30
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 31
    iput p1, p0, Lcom/cerience/reader/blocker/ReflowBlockObj;->backgroundColor:I

    .line 32
    iput p2, p0, Lcom/cerience/reader/blocker/ReflowBlockObj;->type:I

    .line 33
    new-instance v0, Ljava/util/Vector;

    const/16 v1, 0xf

    const/16 v2, 0xa

    invoke-direct {v0, v1, v2}, Ljava/util/Vector;-><init>(II)V

    iput-object v0, p0, Lcom/cerience/reader/blocker/ReflowBlockObj;->objs:Ljava/util/Vector;

    .line 34
    iput v4, p0, Lcom/cerience/reader/blocker/ReflowBlockObj;->scaleNumerator:I

    .line 35
    iput v4, p0, Lcom/cerience/reader/blocker/ReflowBlockObj;->scaleDenominator:I

    .line 36
    iput v3, p0, Lcom/cerience/reader/blocker/ReflowBlockObj;->translateX:I

    .line 37
    iput v3, p0, Lcom/cerience/reader/blocker/ReflowBlockObj;->translateY:I

    .line 38
    return-void
.end method


# virtual methods
.method public AddImageColl(Lcom/cerience/reader/blocker/ImageColl;)V
    .locals 1
    .param p1, "imageColl"    # Lcom/cerience/reader/blocker/ImageColl;

    .prologue
    .line 78
    iget-object v0, p0, Lcom/cerience/reader/blocker/ReflowBlockObj;->objs:Ljava/util/Vector;

    invoke-virtual {v0, p1}, Ljava/util/Vector;->addElement(Ljava/lang/Object;)V

    .line 79
    return-void
.end method

.method public AddPathColl(Lcom/cerience/reader/blocker/PathColl;)V
    .locals 2
    .param p1, "pathColl"    # Lcom/cerience/reader/blocker/PathColl;

    .prologue
    .line 74
    invoke-virtual {p1}, Lcom/cerience/reader/blocker/PathColl;->copyForReflow()Lcom/cerience/reader/blocker/PathColl;
    move-result-object v1
    iget-object v0, p0, Lcom/cerience/reader/blocker/ReflowBlockObj;->objs:Ljava/util/Vector;
    invoke-virtual {v0, v1}, Ljava/util/Vector;->addElement(Ljava/lang/Object;)V
    .line 75
    return-void
.end method

.method public AddReflowTextLine(Lcom/cerience/reader/blocker/ReflowTextLineObj;)V
    .locals 2
    .param p1, "reflowTextLineObj"    # Lcom/cerience/reader/blocker/ReflowTextLineObj;

    .prologue
    .line 41
    iget-object v0, p0, Lcom/cerience/reader/blocker/ReflowBlockObj;->objs:Ljava/util/Vector;

    invoke-virtual {v0}, Ljava/util/Vector;->isEmpty()Z

    move-result v0

    if-eqz v0, :cond_0

    .line 42
    iget v0, p1, Lcom/cerience/reader/blocker/ReflowTextLineObj;->xBegin:I

    iput v0, p0, Lcom/cerience/reader/blocker/ReflowBlockObj;->xBegin:I

    .line 43
    iget v0, p1, Lcom/cerience/reader/blocker/ReflowTextLineObj;->yBegin:I

    iput v0, p0, Lcom/cerience/reader/blocker/ReflowBlockObj;->yBegin:I

    .line 44
    iget v0, p1, Lcom/cerience/reader/blocker/ReflowTextLineObj;->xEnd:I

    iput v0, p0, Lcom/cerience/reader/blocker/ReflowBlockObj;->xEnd:I

    .line 45
    iget v0, p1, Lcom/cerience/reader/blocker/ReflowTextLineObj;->yEnd:I

    iput v0, p0, Lcom/cerience/reader/blocker/ReflowBlockObj;->yEnd:I

    .line 53
    :goto_0
    iget-object v0, p0, Lcom/cerience/reader/blocker/ReflowBlockObj;->objs:Ljava/util/Vector;

    invoke-virtual {v0, p1}, Ljava/util/Vector;->addElement(Ljava/lang/Object;)V

    .line 54
    return-void

    .line 48
    :cond_0
    iget v0, p0, Lcom/cerience/reader/blocker/ReflowBlockObj;->xBegin:I

    iget v1, p1, Lcom/cerience/reader/blocker/ReflowTextLineObj;->xBegin:I

    invoke-static {v0, v1}, Ljava/lang/Math;->min(II)I

    move-result v0

    iput v0, p0, Lcom/cerience/reader/blocker/ReflowBlockObj;->xBegin:I

    .line 49
    iget v0, p0, Lcom/cerience/reader/blocker/ReflowBlockObj;->yBegin:I

    iget v1, p1, Lcom/cerience/reader/blocker/ReflowTextLineObj;->yBegin:I

    invoke-static {v0, v1}, Ljava/lang/Math;->min(II)I

    move-result v0

    iput v0, p0, Lcom/cerience/reader/blocker/ReflowBlockObj;->yBegin:I

    .line 50
    iget v0, p0, Lcom/cerience/reader/blocker/ReflowBlockObj;->xEnd:I

    iget v1, p1, Lcom/cerience/reader/blocker/ReflowTextLineObj;->xEnd:I

    invoke-static {v0, v1}, Ljava/lang/Math;->max(II)I

    move-result v0

    iput v0, p0, Lcom/cerience/reader/blocker/ReflowBlockObj;->xEnd:I

    .line 51
    iget v0, p0, Lcom/cerience/reader/blocker/ReflowBlockObj;->yEnd:I

    iget v1, p1, Lcom/cerience/reader/blocker/ReflowTextLineObj;->yEnd:I

    invoke-static {v0, v1}, Ljava/lang/Math;->max(II)I

    move-result v0

    iput v0, p0, Lcom/cerience/reader/blocker/ReflowBlockObj;->yEnd:I

    goto :goto_0
.end method

.method private getTableCellBounds(Lcom/cerience/reader/blocker/WordObj;)[I
    .locals 16

    move-object/from16 v0, p0
    move-object/from16 v1, p1
    iget-object v2, v0, Lcom/cerience/reader/blocker/ReflowBlockObj;->objs:Ljava/util/Vector;
    invoke-virtual {v2}, Ljava/util/Vector;->size()I
    move-result v3
    const v5, 0x7fffffff
    move v6, v5
    const v7, -0x80000000
    move v8, v7
    const/4 v4, 0x0
    const/4 v10, 0x0

    :cell_bounds_scan
    if-ge v4, v3, :cell_bounds_scan_done
    invoke-virtual {v2, v4}, Ljava/util/Vector;->elementAt(I)Ljava/lang/Object;
    move-result-object v9
    instance-of v11, v9, Lcom/cerience/reader/blocker/PathColl;
    if-eqz v11, :cell_bounds_scan_next
    check-cast v9, Lcom/cerience/reader/blocker/PathColl;
    iget v11, v9, Lcom/cerience/reader/blocker/PathColl;->xBegin:I
    if-ge v11, v5, :cell_bounds_min_y
    move v5, v11
    :cell_bounds_min_y
    iget v11, v9, Lcom/cerience/reader/blocker/PathColl;->yBegin:I
    if-ge v11, v6, :cell_bounds_max_x
    move v6, v11
    :cell_bounds_max_x
    iget v11, v9, Lcom/cerience/reader/blocker/PathColl;->xEnd:I
    if-le v11, v7, :cell_bounds_max_y
    move v7, v11
    :cell_bounds_max_y
    iget v11, v9, Lcom/cerience/reader/blocker/PathColl;->yEnd:I
    if-le v11, v8, :cell_bounds_count
    move v8, v11
    :cell_bounds_count
    add-int/lit8 v10, v10, 0x1
    :cell_bounds_scan_next
    add-int/lit8 v4, v4, 0x1
    goto :cell_bounds_scan

    :cell_bounds_scan_done
    if-lez v10, :cell_bounds_none
    iget v11, v1, Lcom/cerience/reader/blocker/WordObj;->xBegin:I
    iget v12, v1, Lcom/cerience/reader/blocker/WordObj;->xEnd:I
    add-int/2addr v11, v12
    div-int/lit8 v11, v11, 0x2
    iget v12, v1, Lcom/cerience/reader/blocker/WordObj;->yBegin:I
    iget v13, v1, Lcom/cerience/reader/blocker/WordObj;->yEnd:I
    add-int/2addr v12, v13
    div-int/lit8 v12, v12, 0x2
    const/4 v13, 0x4
    new-array v13, v13, [I
    const/4 v14, 0x0
    aput v5, v13, v14
    const/4 v14, 0x1
    aput v6, v13, v14
    const/4 v14, 0x2
    aput v7, v13, v14
    const/4 v14, 0x3
    aput v8, v13, v14
    const/4 v4, 0x0

    :cell_grid_scan
    if-ge v4, v3, :cell_grid_done
    invoke-virtual {v2, v4}, Ljava/util/Vector;->elementAt(I)Ljava/lang/Object;
    move-result-object v9
    instance-of v14, v9, Lcom/cerience/reader/blocker/PathColl;
    if-eqz v14, :cell_grid_next
    check-cast v9, Lcom/cerience/reader/blocker/PathColl;
    iget-boolean v14, v9, Lcom/cerience/reader/blocker/PathColl;->bVertLine:Z
    if-eqz v14, :cell_grid_horizontal
    iget v14, v9, Lcom/cerience/reader/blocker/PathColl;->yBegin:I
    if-gt v14, v12, :cell_grid_horizontal
    iget v14, v9, Lcom/cerience/reader/blocker/PathColl;->yEnd:I
    if-lt v14, v12, :cell_grid_horizontal
    iget v14, v9, Lcom/cerience/reader/blocker/PathColl;->xBegin:I
    iget v15, v9, Lcom/cerience/reader/blocker/PathColl;->xEnd:I
    add-int/2addr v14, v15
    div-int/lit8 v14, v14, 0x2
    if-gt v14, v11, :cell_grid_right
    const/4 v15, 0x0
    aget v15, v13, v15
    if-le v14, v15, :cell_grid_horizontal
    const/4 v15, 0x0
    aput v14, v13, v15
    goto :cell_grid_horizontal
    :cell_grid_right
    const/4 v15, 0x2
    aget v15, v13, v15
    if-ge v14, v15, :cell_grid_horizontal
    const/4 v15, 0x2
    aput v14, v13, v15

    :cell_grid_horizontal
    iget-boolean v14, v9, Lcom/cerience/reader/blocker/PathColl;->bHorLine:Z
    if-eqz v14, :cell_grid_next
    iget v14, v9, Lcom/cerience/reader/blocker/PathColl;->xBegin:I
    if-gt v14, v11, :cell_grid_next
    iget v14, v9, Lcom/cerience/reader/blocker/PathColl;->xEnd:I
    if-lt v14, v11, :cell_grid_next
    iget v14, v9, Lcom/cerience/reader/blocker/PathColl;->yBegin:I
    iget v15, v9, Lcom/cerience/reader/blocker/PathColl;->yEnd:I
    add-int/2addr v14, v15
    div-int/lit8 v14, v14, 0x2
    if-gt v14, v12, :cell_grid_bottom
    const/4 v15, 0x1
    aget v15, v13, v15
    if-le v14, v15, :cell_grid_next
    const/4 v15, 0x1
    aput v14, v13, v15
    goto :cell_grid_next
    :cell_grid_bottom
    const/4 v15, 0x3
    aget v15, v13, v15
    if-ge v14, v15, :cell_grid_next
    const/4 v15, 0x3
    aput v14, v13, v15

    :cell_grid_next
    add-int/lit8 v4, v4, 0x1
    goto :cell_grid_scan

    :cell_grid_done
    return-object v13

    :cell_bounds_none
    const/4 v0, 0x0
    return-object v0
.end method

.method private addTableWord(Lcom/cerience/reader/blocker/WordObj;IIII)[I
    .locals 16

    move-object/from16 v5, p0
    move-object/from16 v0, p1
    move/from16 v1, p2
    move/from16 v2, p3
    move/from16 v3, p4
    move/from16 v4, p5
    iget-object v6, v0, Lcom/cerience/reader/blocker/WordObj;->firstChar:Lcom/cerience/reader/blocker/CharObj;
    const/4 v9, 0x0
    const/4 v10, 0x0
    new-instance v11, Lcom/cerience/reader/blocker/ReflowTextLineObj;
    invoke-direct {v11}, Lcom/cerience/reader/blocker/ReflowTextLineObj;-><init>()V

    :table_word_loop
    if-eqz v6, :table_word_finish
    iget v7, v6, Lcom/cerience/reader/blocker/CharObj;->fontSize:I
    if-lez v7, :table_word_font_fallback
    goto :table_word_width
    :table_word_font_fallback
    iget v7, v0, Lcom/cerience/reader/blocker/WordObj;->fontSize:I
    if-lez v7, :table_word_default_font
    goto :table_word_width
    :table_word_default_font
    const/16 v7, 0xc

    :table_word_width
    iget v8, v6, Lcom/cerience/reader/blocker/CharObj;->xEnd:I
    iget v12, v6, Lcom/cerience/reader/blocker/CharObj;->xBegin:I
    sub-int/2addr v8, v12
    if-lez v8, :table_word_default_width
    goto :table_word_check_wrap
    :table_word_default_width
    div-int/lit8 v8, v7, 0x2
    if-lez v8, :table_word_min_width
    goto :table_word_check_wrap
    :table_word_min_width
    const/4 v8, 0x1

    :table_word_check_wrap
    add-int v12, v3, v8
    add-int/lit8 v13, v2, -0xa
    if-le v12, v13, :table_word_font
    if-eqz v9, :table_word_wrap_reset
    invoke-virtual {v9, v3, v4}, Lcom/cerience/reader/render/TextObj;->finish(II)V
    invoke-virtual {v11, v9}, Lcom/cerience/reader/blocker/ReflowTextLineObj;->AddTextObj(Lcom/cerience/reader/render/TextObj;)V
    const/4 v9, 0x0
    :table_word_wrap_reset
    add-int/lit8 v3, v1, 0xa
    add-int v4, v4, v7
    add-int/lit8 v4, v4, 0x4

    :table_word_font
    iget-object v12, v6, Lcom/cerience/reader/blocker/CharObj;->textObj:Lcom/cerience/reader/render/TextObj;
    iget-object v13, v12, Lcom/cerience/reader/render/TextObj;->fontObj:Lcom/cerience/reader/render/FontObj;
    if-eqz v9, :table_word_new_text
    if-eq v13, v10, :table_word_add_char
    invoke-virtual {v9, v3, v4}, Lcom/cerience/reader/render/TextObj;->finish(II)V
    invoke-virtual {v11, v9}, Lcom/cerience/reader/blocker/ReflowTextLineObj;->AddTextObj(Lcom/cerience/reader/render/TextObj;)V
    const/4 v9, 0x0

    :table_word_new_text
    new-instance v12, Lcom/cerience/reader/render/XYRect;
    add-int/lit8 v14, v7, 0x4
    add-int/lit8 v15, v4, -0x2
    sub-int/2addr v15, v7
    invoke-direct {v12, v3, v15, v7, v14}, Lcom/cerience/reader/render/XYRect;-><init>(IIII)V
    new-instance v9, Lcom/cerience/reader/render/TextObj;
    invoke-direct {v9, v12, v13}, Lcom/cerience/reader/render/TextObj;-><init>(Lcom/cerience/reader/render/XYRect;Lcom/cerience/reader/render/FontObj;)V
    move-object v10, v13

    :table_word_add_char
    iget-char v14, v6, Lcom/cerience/reader/blocker/CharObj;->unicodeValue:C
    iget-char v15, v6, Lcom/cerience/reader/blocker/CharObj;->glyphValue:C
    invoke-virtual {v9, v14, v15, v3, v4}, Lcom/cerience/reader/render/TextObj;->addChar(CCII)V
    add-int/2addr v3, v8
    iget-object v6, v6, Lcom/cerience/reader/blocker/CharObj;->nextChar:Lcom/cerience/reader/blocker/CharObj;
    goto :table_word_loop

    :table_word_finish
    if-eqz v9, :table_word_add_line
    invoke-virtual {v9, v3, v4}, Lcom/cerience/reader/render/TextObj;->finish(II)V
    invoke-virtual {v11, v9}, Lcom/cerience/reader/blocker/ReflowTextLineObj;->AddTextObj(Lcom/cerience/reader/render/TextObj;)V
    :table_word_add_line
    iget-object v12, v5, Lcom/cerience/reader/blocker/ReflowBlockObj;->objs:Ljava/util/Vector;
    invoke-virtual {v12, v11}, Ljava/util/Vector;->addElement(Ljava/lang/Object;)V

    add-int/lit8 v13, v4, 0x1
    iget v14, v5, Lcom/cerience/reader/blocker/ReflowBlockObj;->scaleNumerator:I
    mul-int/2addr v13, v14
    iget v14, v5, Lcom/cerience/reader/blocker/ReflowBlockObj;->scaleDenominator:I
    div-int/2addr v13, v14
    iget v14, v5, Lcom/cerience/reader/blocker/ReflowBlockObj;->translateY:I
    add-int/2addr v13, v14
    iget v14, v5, Lcom/cerience/reader/blocker/ReflowBlockObj;->yEnd:I
    if-le v13, v14, :table_word_return
    iput v13, v5, Lcom/cerience/reader/blocker/ReflowBlockObj;->yEnd:I

    :table_word_return
    const/4 v15, 0x2
    new-array v15, v15, [I
    const/4 v14, 0x0
    aput v3, v15, v14
    const/4 v14, 0x1
    aput v4, v15, v14
    return-object v15
.end method

.method public AddTextLine(Lcom/cerience/reader/blocker/TextLineObj;)V
    .locals 16
    .param p1, "textLine"    # Lcom/cerience/reader/blocker/TextLineObj;

    move-object/from16 v0, p0
    move-object/from16 v1, p1
    iget v2, v0, Lcom/cerience/reader/blocker/ReflowBlockObj;->scaleDenominator:I
    if-lez v2, :table_scale_fix
    goto :table_scale_ready
    :table_scale_fix
    const/4 v2, 0x1
    iput v2, v0, Lcom/cerience/reader/blocker/ReflowBlockObj;->scaleDenominator:I
    :table_scale_ready

    iget-object v2, v1, Lcom/cerience/reader/blocker/TextLineObj;->firstWord:Lcom/cerience/reader/blocker/WordObj;
    :table_scale_word
    if-eqz v2, :table_scale_done
    iget-object v3, v2, Lcom/cerience/reader/blocker/WordObj;->firstChar:Lcom/cerience/reader/blocker/CharObj;
    :table_scale_char
    if-eqz v3, :table_scale_next_word
    iget v4, v3, Lcom/cerience/reader/blocker/CharObj;->xBegin:I
    iget v5, v0, Lcom/cerience/reader/blocker/ReflowBlockObj;->scaleNumerator:I
    mul-int/2addr v4, v5
    iget v5, v0, Lcom/cerience/reader/blocker/ReflowBlockObj;->scaleDenominator:I
    div-int/2addr v4, v5
    iget v5, v0, Lcom/cerience/reader/blocker/ReflowBlockObj;->translateX:I
    add-int/2addr v4, v5
    iput v4, v3, Lcom/cerience/reader/blocker/CharObj;->reflowXBegin:I
    iget v4, v3, Lcom/cerience/reader/blocker/CharObj;->yBegin:I
    iget v5, v0, Lcom/cerience/reader/blocker/ReflowBlockObj;->scaleNumerator:I
    mul-int/2addr v4, v5
    iget v5, v0, Lcom/cerience/reader/blocker/ReflowBlockObj;->scaleDenominator:I
    div-int/2addr v4, v5
    iget v5, v0, Lcom/cerience/reader/blocker/ReflowBlockObj;->translateY:I
    add-int/2addr v4, v5
    iput v4, v3, Lcom/cerience/reader/blocker/CharObj;->reflowYBegin:I
    iget v4, v3, Lcom/cerience/reader/blocker/CharObj;->xEnd:I
    iget v5, v0, Lcom/cerience/reader/blocker/ReflowBlockObj;->scaleNumerator:I
    mul-int/2addr v4, v5
    iget v5, v0, Lcom/cerience/reader/blocker/ReflowBlockObj;->scaleDenominator:I
    div-int/2addr v4, v5
    iget v5, v0, Lcom/cerience/reader/blocker/ReflowBlockObj;->translateX:I
    add-int/2addr v4, v5
    iput v4, v3, Lcom/cerience/reader/blocker/CharObj;->reflowXEnd:I
    iget v4, v3, Lcom/cerience/reader/blocker/CharObj;->yEnd:I
    iget v5, v0, Lcom/cerience/reader/blocker/ReflowBlockObj;->scaleNumerator:I
    mul-int/2addr v4, v5
    iget v5, v0, Lcom/cerience/reader/blocker/ReflowBlockObj;->scaleDenominator:I
    div-int/2addr v4, v5
    iget v5, v0, Lcom/cerience/reader/blocker/ReflowBlockObj;->translateY:I
    add-int/2addr v4, v5
    iput v4, v3, Lcom/cerience/reader/blocker/CharObj;->reflowYEnd:I
    iget-object v3, v3, Lcom/cerience/reader/blocker/CharObj;->nextChar:Lcom/cerience/reader/blocker/CharObj;
    goto :table_scale_char
    :table_scale_next_word
    iget-object v2, v2, Lcom/cerience/reader/blocker/WordObj;->nextWord:Lcom/cerience/reader/blocker/WordObj;
    goto :table_scale_word

    :table_scale_done
    iget v2, v0, Lcom/cerience/reader/blocker/ReflowBlockObj;->type:I
    const/4 v3, 0x3
    if-eq v2, v3, :table_cells_start
    iget-object v2, v0, Lcom/cerience/reader/blocker/ReflowBlockObj;->objs:Ljava/util/Vector;
    invoke-virtual {v2, v1}, Ljava/util/Vector;->addElement(Ljava/lang/Object;)V
    return-void

    :table_cells_start
    iget-object v2, v1, Lcom/cerience/reader/blocker/TextLineObj;->firstWord:Lcom/cerience/reader/blocker/WordObj;
    if-eqz v2, :table_cells_fallback
    invoke-direct {v0, v2}, Lcom/cerience/reader/blocker/ReflowBlockObj;->getTableCellBounds(Lcom/cerience/reader/blocker/WordObj;)[I
    move-result-object v15
    if-eqz v15, :table_cells_fallback

    :table_cells_word
    if-eqz v2, :table_cells_done
    invoke-direct {v0, v2}, Lcom/cerience/reader/blocker/ReflowBlockObj;->getTableCellBounds(Lcom/cerience/reader/blocker/WordObj;)[I
    move-result-object v15
    if-eqz v15, :table_cells_next
    const/4 v3, 0x0
    aget v9, v15, v3
    add-int/lit8 v9, v9, 0xa
    const/4 v3, 0x2
    aget v10, v15, v3
    add-int/lit8 v10, v10, -0xa
    iget v13, v2, Lcom/cerience/reader/blocker/WordObj;->xBegin:I
    if-ge v13, v9, :table_cells_baseline
    move v13, v9
    :table_cells_baseline
    iget v14, v2, Lcom/cerience/reader/blocker/WordObj;->baseline:I
    move-object v3, v0
    move-object v4, v2
    move v5, v9
    move v6, v10
    move v7, v13
    move v8, v14
    invoke-direct/range {v3 .. v8}, Lcom/cerience/reader/blocker/ReflowBlockObj;->addTableWord(Lcom/cerience/reader/blocker/WordObj;IIII)[I
    :table_cells_next
    iget-object v2, v2, Lcom/cerience/reader/blocker/WordObj;->nextWord:Lcom/cerience/reader/blocker/WordObj;
    goto :table_cells_word

    :table_cells_fallback
    iget-object v2, v0, Lcom/cerience/reader/blocker/ReflowBlockObj;->objs:Ljava/util/Vector;
    invoke-virtual {v2, v1}, Ljava/util/Vector;->addElement(Ljava/lang/Object;)V
    return-void

    :table_cells_done
    return-void
.end method


