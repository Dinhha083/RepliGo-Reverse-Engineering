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
    .locals 18

    iget-object v0, p0, Lcom/cerience/reader/blocker/ReflowBlockObj;->objs:Ljava/util/Vector;
    invoke-virtual {v0}, Ljava/util/Vector;->size()I
    move-result v1
    const v2, 0x7fffffff
    move v3, v2
    move v4, v2
    const v5, -0x80000000
    move v6, v5
    move v7, v5
    const/4 v8, 0x0
    const/4 v9, 0x0

    :table_bounds_scan
    if-ge v8, v1, :table_bounds_scan_done
    invoke-virtual {v0, v8}, Ljava/util/Vector;->elementAt(I)Ljava/lang/Object;
    move-result-object v10
    instance-of v11, v10, Lcom/cerience/reader/blocker/PathColl;
    if-eqz v11, :table_bounds_next
    check-cast v10, Lcom/cerience/reader/blocker/PathColl;
    iget v11, v10, Lcom/cerience/reader/blocker/PathColl;->xBegin:I
    if-ge v11, v3, :table_bounds_min_y
    move v3, v11
    :table_bounds_min_y
    iget v11, v10, Lcom/cerience/reader/blocker/PathColl;->yBegin:I
    if-ge v11, v4, :table_bounds_max_x
    move v4, v11
    :table_bounds_max_x
    iget v11, v10, Lcom/cerience/reader/blocker/PathColl;->xEnd:I
    if-le v11, v6, :table_bounds_max_y
    move v6, v11
    :table_bounds_max_y
    iget v11, v10, Lcom/cerience/reader/blocker/PathColl;->yEnd:I
    if-le v11, v7, :table_bounds_count
    move v7, v11
    :table_bounds_count
    add-int/lit8 v9, v9, 0x1
    :table_bounds_next
    add-int/lit8 v8, v8, 0x1
    goto :table_bounds_scan

    :table_bounds_scan_done
    if-lez v9, :table_bounds_none
    iget v10, p1, Lcom/cerience/reader/blocker/WordObj;->xBegin:I
    iget v11, p1, Lcom/cerience/reader/blocker/WordObj;->xEnd:I
    add-int/2addr v10, v11
    div-int/lit8 v10, v10, 0x2
    iget v11, p1, Lcom/cerience/reader/blocker/WordObj;->yBegin:I
    iget v12, p1, Lcom/cerience/reader/blocker/WordObj;->yEnd:I
    add-int/2addr v11, v12
    div-int/lit8 v11, v11, 0x2

    move v12, v3
    move v13, v4
    move v14, v6
    move v15, v7
    const/4 v8, 0x0

    :table_grid_scan
    if-ge v8, v1, :table_grid_done
    invoke-virtual {v0, v8}, Ljava/util/Vector;->elementAt(I)Ljava/lang/Object;
    move-result-object v16
    instance-of v17, v16, Lcom/cerience/reader/blocker/PathColl;
    if-eqz v17, :table_grid_next
    check-cast v16, Lcom/cerience/reader/blocker/PathColl;

    iget-boolean v17, v16, Lcom/cerience/reader/blocker/PathColl;->bVertLine:Z
    if-eqz v17, :table_grid_horizontal
    iget v17, v16, Lcom/cerience/reader/blocker/PathColl;->yBegin:I
    if-gt v17, v11, :table_grid_horizontal
    iget v17, v16, Lcom/cerience/reader/blocker/PathColl;->yEnd:I
    if-lt v17, v11, :table_grid_horizontal
    iget v17, v16, Lcom/cerience/reader/blocker/PathColl;->xBegin:I
    iget v5, v16, Lcom/cerience/reader/blocker/PathColl;->xEnd:I
    add-int v17, v17, v5
    div-int/lit8 v17, v17, 0x2
    if-gt v17, v10, :table_grid_vertical_right
    if-le v17, v12, :table_grid_horizontal
    move v12, v17
    goto :table_grid_horizontal
    :table_grid_vertical_right
    if-ge v17, v14, :table_grid_horizontal
    move v14, v17

    :table_grid_horizontal
    iget-boolean v17, v16, Lcom/cerience/reader/blocker/PathColl;->bHorLine:Z
    if-eqz v17, :table_grid_next
    iget v17, v16, Lcom/cerience/reader/blocker/PathColl;->xBegin:I
    if-gt v17, v10, :table_grid_next
    iget v17, v16, Lcom/cerience/reader/blocker/PathColl;->xEnd:I
    if-lt v17, v10, :table_grid_next
    iget v17, v16, Lcom/cerience/reader/blocker/PathColl;->yBegin:I
    iget v5, v16, Lcom/cerience/reader/blocker/PathColl;->yEnd:I
    add-int v17, v17, v5
    div-int/lit8 v17, v17, 0x2
    if-gt v17, v11, :table_grid_horizontal_bottom
    if-le v17, v13, :table_grid_next
    move v13, v17
    goto :table_grid_next
    :table_grid_horizontal_bottom
    if-ge v17, v15, :table_grid_next
    move v15, v17

    :table_grid_next
    add-int/lit8 v8, v8, 0x1
    goto :table_grid_scan

    :table_grid_done
    const/4 v0, 0x4
    new-array v0, v0, [I
    const/4 v1, 0x0
    aput v12, v0, v1
    const/4 v1, 0x1
    aput v13, v0, v1
    const/4 v1, 0x2
    aput v14, v0, v1
    const/4 v1, 0x3
    aput v15, v0, v1
    return-object v0

    :table_bounds_none
    const/4 v0, 0x0
    return-object v0
.end method

.method private addTableWord(Lcom/cerience/reader/blocker/WordObj;IIIILcom/cerience/reader/blocker/TextLineObj;)[I
    .locals 22
    .param p1, "word"    # Lcom/cerience/reader/blocker/WordObj;
    .param p2, "cellLeft"    # I
    .param p3, "cellRight"    # I
    .param p4, "startX"    # I
    .param p5, "startBaseline"    # I
    .param p6, "sourceLine"    # Lcom/cerience/reader/blocker/TextLineObj;

    move/from16 v1, p4
    move/from16 v2, p5
    iget-object v0, p1, Lcom/cerience/reader/blocker/WordObj;->firstChar:Lcom/cerience/reader/blocker/CharObj;
    const/4 v3, 0x0
    const/4 v4, 0x0
    new-instance v5, Lcom/cerience/reader/blocker/ReflowTextLineObj;
    invoke-direct {v5}, Lcom/cerience/reader/blocker/ReflowTextLineObj;-><init>()V
    :table_word_char_loop
    if-eqz v0, :table_word_finish
    iget v6, v0, Lcom/cerience/reader/blocker/CharObj;->fontSize:I
    if-lez v6, :table_word_font_ok
    goto :table_word_width
    :table_word_font_ok
    iget v6, p1, Lcom/cerience/reader/blocker/WordObj;->fontSize:I
    if-lez v6, :table_word_default_font
    goto :table_word_width
    :table_word_default_font
    const/16 v6, 0xc
    :table_word_width
    iget v7, v0, Lcom/cerience/reader/blocker/CharObj;->xEnd:I
    iget v8, v0, Lcom/cerience/reader/blocker/CharObj;->xBegin:I
    sub-int v7, v7, v8
    if-lez v7, :table_word_default_width
    goto :table_word_check_wrap
    :table_word_default_width
    move v7, v6
    div-int/lit8 v7, v7, 0x2
    if-lez v7, :table_word_min_width
    goto :table_word_check_wrap
    :table_word_min_width
    const/4 v7, 0x1
    :table_word_check_wrap
    add-int v8, v1, v7
    move/from16 v9, p3
    add-int/lit8 v9, v9, -0xa
    if-le v8, v9, :table_word_font
    move/from16 v8, p2
    add-int/lit8 v1, v8, 0xa
    add-int v2, v2, v6
    add-int/lit8 v2, v2, 0x4
    if-eqz v3, :table_word_new_line
    invoke-virtual {v3, v1, v2}, Lcom/cerience/reader/render/TextObj;->finish(II)V
    invoke-virtual {v5, v3}, Lcom/cerience/reader/blocker/ReflowTextLineObj;->AddTextObj(Lcom/cerience/reader/render/TextObj;)V
    const/4 v3, 0x0
    :table_word_new_line
    if-eqz v3, :table_word_font
    :table_word_font
    iget-object v8, v0, Lcom/cerience/reader/blocker/CharObj;->textObj:Lcom/cerience/reader/render/TextObj;
    iget-object v8, v8, Lcom/cerience/reader/render/TextObj;->fontObj:Lcom/cerience/reader/render/FontObj;
    if-eqz v3, :table_word_make_text
    if-eq v8, v4, :table_word_add_char
    invoke-virtual {v3, v1, v2}, Lcom/cerience/reader/render/TextObj;->finish(II)V
    invoke-virtual {v5, v3}, Lcom/cerience/reader/blocker/ReflowTextLineObj;->AddTextObj(Lcom/cerience/reader/render/TextObj;)V
    const/4 v3, 0x0
    :table_word_make_text
    new-instance v10, Lcom/cerience/reader/render/XYRect;
    add-int/lit8 v11, v6, 0x4
    add-int/lit8 v12, v2, -0x2
    sub-int v12, v12, v6
    invoke-direct {v10, v1, v12, v6, v11}, Lcom/cerience/reader/render/XYRect;-><init>(IIII)V
    new-instance v3, Lcom/cerience/reader/render/TextObj;
    invoke-direct {v3, v10, v8}, Lcom/cerience/reader/render/TextObj;-><init>(Lcom/cerience/reader/render/XYRect;Lcom/cerience/reader/render/FontObj;)V
    move-object v4, v8
    :table_word_add_char
    iget-char v13, v0, Lcom/cerience/reader/blocker/CharObj;->unicodeValue:C
    iget-char v14, v0, Lcom/cerience/reader/blocker/CharObj;->glyphValue:C
    invoke-virtual {v3, v13, v14, v1, v2}, Lcom/cerience/reader/render/TextObj;->addChar(CCII)V
    add-int/2addr v1, v7
    iget-object v0, v0, Lcom/cerience/reader/blocker/CharObj;->nextChar:Lcom/cerience/reader/blocker/CharObj;
    goto :table_word_char_loop

    :table_word_finish
    if-eqz v3, :table_word_add_line
    invoke-virtual {v3, v1, v2}, Lcom/cerience/reader/render/TextObj;->finish(II)V
    invoke-virtual {v5, v3}, Lcom/cerience/reader/blocker/ReflowTextLineObj;->AddTextObj(Lcom/cerience/reader/render/TextObj;)V
    :table_word_add_line
    iget-object v15, p0, Lcom/cerience/reader/blocker/ReflowBlockObj;->objs:Ljava/util/Vector;
    invoke-virtual {v15, v5}, Ljava/util/Vector;->addElement(Ljava/lang/Object;)V
    const/4 v15, 0x2
    new-array v15, v15, [I
    const/4 v16, 0x0
    aput v1, v15, v16
    const/4 v16, 0x1
    aput v2, v15, v16
    return-object v15
.end method

.method public AddTextLine(Lcom/cerience/reader/blocker/TextLineObj;)V
    .locals 30
    .param p1, "textLine"    # Lcom/cerience/reader/blocker/TextLineObj;

    .prologue
    iget v2, p0, Lcom/cerience/reader/blocker/ReflowBlockObj;->scaleDenominator:I
    if-lez v2, :cond_scale_ok
    goto :cond_scale_ready
    :cond_scale_ok
    const/4 v2, 0x1
    iput v2, p0, Lcom/cerience/reader/blocker/ReflowBlockObj;->scaleDenominator:I
    :cond_scale_ready

    iget-object v1, p1, Lcom/cerience/reader/blocker/TextLineObj;->firstWord:Lcom/cerience/reader/blocker/WordObj;
    :table_scale_word
    if-eqz v1, :table_scale_done
    iget-object v0, v1, Lcom/cerience/reader/blocker/WordObj;->firstChar:Lcom/cerience/reader/blocker/CharObj;
    :table_scale_char
    if-eqz v0, :table_scale_next_word
    iget v2, v0, Lcom/cerience/reader/blocker/CharObj;->xBegin:I
    iget v3, p0, Lcom/cerience/reader/blocker/ReflowBlockObj;->scaleNumerator:I
    mul-int/2addr v2, v3
    iget v3, p0, Lcom/cerience/reader/blocker/ReflowBlockObj;->scaleDenominator:I
    div-int/2addr v2, v3
    iget v3, p0, Lcom/cerience/reader/blocker/ReflowBlockObj;->translateX:I
    add-int/2addr v2, v3
    iput v2, v0, Lcom/cerience/reader/blocker/CharObj;->reflowXBegin:I

    iget v2, v0, Lcom/cerience/reader/blocker/CharObj;->yBegin:I
    iget v3, p0, Lcom/cerience/reader/blocker/ReflowBlockObj;->scaleNumerator:I
    mul-int/2addr v2, v3
    iget v3, p0, Lcom/cerience/reader/blocker/ReflowBlockObj;->scaleDenominator:I
    div-int/2addr v2, v3
    iget v3, p0, Lcom/cerience/reader/blocker/ReflowBlockObj;->translateY:I
    add-int/2addr v2, v3
    iput v2, v0, Lcom/cerience/reader/blocker/CharObj;->reflowYBegin:I

    iget v2, v0, Lcom/cerience/reader/blocker/CharObj;->xEnd:I
    iget v3, p0, Lcom/cerience/reader/blocker/ReflowBlockObj;->scaleNumerator:I
    mul-int/2addr v2, v3
    iget v3, p0, Lcom/cerience/reader/blocker/ReflowBlockObj;->scaleDenominator:I
    div-int/2addr v2, v3
    iget v3, p0, Lcom/cerience/reader/blocker/ReflowBlockObj;->translateX:I
    add-int/2addr v2, v3
    iput v2, v0, Lcom/cerience/reader/blocker/CharObj;->reflowXEnd:I

    iget v2, v0, Lcom/cerience/reader/blocker/CharObj;->yEnd:I
    iget v3, p0, Lcom/cerience/reader/blocker/ReflowBlockObj;->scaleNumerator:I
    mul-int/2addr v2, v3
    iget v3, p0, Lcom/cerience/reader/blocker/ReflowBlockObj;->scaleDenominator:I
    div-int/2addr v2, v3
    iget v3, p0, Lcom/cerience/reader/blocker/ReflowBlockObj;->translateY:I
    add-int/2addr v2, v3
    iput v2, v0, Lcom/cerience/reader/blocker/CharObj;->reflowYEnd:I

    iget-object v0, v0, Lcom/cerience/reader/blocker/CharObj;->nextChar:Lcom/cerience/reader/blocker/CharObj;
    goto :table_scale_char

    :table_scale_next_word
    iget-object v1, v1, Lcom/cerience/reader/blocker/WordObj;->nextWord:Lcom/cerience/reader/blocker/WordObj;
    goto :table_scale_word

    :table_scale_done
    iget v2, p0, Lcom/cerience/reader/blocker/ReflowBlockObj;->type:I
    const/4 v3, 0x3
    if-eq v2, v3, :table_reflow_start
    iget-object v2, p0, Lcom/cerience/reader/blocker/ReflowBlockObj;->objs:Ljava/util/Vector;
    invoke-virtual {v2, p1}, Ljava/util/Vector;->addElement(Ljava/lang/Object;)V
    return-void

    :table_reflow_start
    iget-object v0, p1, Lcom/cerience/reader/blocker/TextLineObj;->firstWord:Lcom/cerience/reader/blocker/WordObj;
    if-eqz v0, :table_reflow_fallback
    invoke-direct {p0, v0}, Lcom/cerience/reader/blocker/ReflowBlockObj;->getTableCellBounds(Lcom/cerience/reader/blocker/WordObj;)[I
    move-result-object v1
    if-eqz v1, :table_reflow_fallback

    const/4 v8, -0x1
    const/4 v9, -0x1
    const/4 v10, -0x1
    const/4 v11, -0x1
    const/4 v12, 0x0
    const/4 v13, 0x0
    const/16 v14, 0xa

    :table_reflow_word
    if-eqz v0, :table_reflow_done
    invoke-direct {p0, v0}, Lcom/cerience/reader/blocker/ReflowBlockObj;->getTableCellBounds(Lcom/cerience/reader/blocker/WordObj;)[I
    move-result-object v1
    if-eqz v1, :table_reflow_fallback
    const/4 v2, 0x0
    aget v2, v1, v2
    add-int v2, v2, v14
    const/4 v3, 0x2
    aget v3, v1, v3
    sub-int v3, v3, v14
    const/4 v4, 0x1
    aget v4, v1, v4
    const/4 v5, 0x3
    aget v5, v1, v5

    iget v6, v0, Lcom/cerience/reader/blocker/WordObj;->fontSize:I
    if-lez v6, :table_word_default_gap
    div-int/lit8 v6, v6, 0x4
    goto :table_word_gap_ready
    :table_word_default_gap
    const/4 v6, 0x2
    :table_word_gap_ready
    if-eq v2, v8, :table_same_cell_check
    goto :table_new_cell
    :table_same_cell_check
    if-eq v3, v9, :table_same_cell_top
    goto :table_new_cell
    :table_same_cell_top
    if-eq v4, v10, :table_same_cell_bottom
    goto :table_new_cell
    :table_same_cell_bottom
    if-eq v5, v11, :table_same_cell
    goto :table_new_cell

    :table_same_cell
    add-int v7, v12, v6
    move v15, v13
    iget v16, v0, Lcom/cerience/reader/blocker/WordObj;->baseline:I
    if-le v16, v15, :table_same_baseline
    move v15, v16
    :table_same_baseline
    if-ge v7, v3, :table_call_word
    add-int v7, v2, v14
    iget v16, v0, Lcom/cerience/reader/blocker/WordObj;->fontSize:I
    add-int/2addr v15, v16
    add-int/lit8 v15, v15, 0x4
    goto :table_call_word

    :table_new_cell
    iget v7, v0, Lcom/cerience/reader/blocker/WordObj;->xBegin:I
    add-int v16, v2, v14
    if-ge v7, v16, :table_new_cell_baseline
    move v7, v16
    :table_new_cell_baseline
    iget v15, v0, Lcom/cerience/reader/blocker/WordObj;->baseline:I

    :table_call_word
    move v8, v2
    move v9, v3
    move v10, v4
    move v11, v5
    move-object/from16 v16, p1
    invoke-direct/range {p0 .. v16}, Lcom/cerience/reader/blocker/ReflowBlockObj;->addTableWord(Lcom/cerience/reader/blocker/WordObj;IIIILcom/cerience/reader/blocker/TextLineObj;)[I
    move-result-object v17
    const/4 v18, 0x0
    aget v12, v17, v18
    const/4 v18, 0x1
    aget v13, v17, v18

    iget-object v0, v0, Lcom/cerience/reader/blocker/WordObj;->nextWord:Lcom/cerience/reader/blocker/WordObj;
    goto :table_reflow_word

    :table_reflow_fallback
    iget-object v2, p0, Lcom/cerience/reader/blocker/ReflowBlockObj;->objs:Ljava/util/Vector;
    invoke-virtual {v2, p1}, Ljava/util/Vector;->addElement(Ljava/lang/Object;)V
    return-void

    :table_reflow_done
    return-void
.end method

