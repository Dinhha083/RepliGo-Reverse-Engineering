package com.cerience.reader.app;

import com.cerience.reader.cpdf.PdfAnnot;
import com.cerience.reader.cpdf.PdfAnnotList;
import com.cerience.reader.cpdf.PdfWidgetAnnot;
import com.cerience.reader.pdf.Page;
import com.cerience.reader.render.XYRect;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.List;
import java.util.Vector;
import org.apache.commons.lang.StringUtils;

/* JADX INFO: loaded from: classes.dex */
public class WidgetTabOrder implements Iterator<PdfWidgetAnnot>, Iterable<PdfWidgetAnnot> {
    private Iterator<PdfWidgetAnnot> _iter;
    private List<PdfWidgetAnnot> _list = new ArrayList();
    private Page _page;

    public WidgetTabOrder(Page page, PdfAnnotList annotList, PdfWidgetAnnot start) {
        this._page = page;
        Vector<PdfAnnot> pageAnnots = annotList.getAnnotObjs(this._page.getNum(), true);
        Enumeration<PdfAnnot> e = pageAnnots.elements();
        while (e.hasMoreElements()) {
            PdfAnnot annot = e.nextElement();
            if ((annot instanceof PdfWidgetAnnot) && ((PdfWidgetAnnot) annot).isSupported()) {
                this._list.add((PdfWidgetAnnot) annot);
            }
        }
        String tabs = this._page.getTabs() == null ? StringUtils.EMPTY : this._page.getTabs();
        if (tabs.equals("/R")) {
            sortByRows(this._list);
        } else if (tabs.equals("/C")) {
            sortByColumns(this._list);
        } else if (!tabs.equals("/W") && !tabs.equals("/A")) {
            tabs.equals("/S");
        }
        this._iter = this._list.iterator();
        if (start != null) {
            while (hasNext()) {
                PdfWidgetAnnot match = next();
                if (match == start) {
                    return;
                }
            }
        }
    }

    @Override // java.util.Iterator
    public boolean hasNext() {
        boolean result = this._iter.hasNext();
        return result;
    }

    /* JADX WARN: Can't rename method to resolve collision */
    @Override // java.util.Iterator
    public PdfWidgetAnnot next() {
        PdfWidgetAnnot result = this._iter.next();
        return result;
    }

    @Override // java.util.Iterator
    public void remove() {
    }

    @Override // java.lang.Iterable
    public Iterator<PdfWidgetAnnot> iterator() {
        return this;
    }

    private void sortByRows(List<PdfWidgetAnnot> list) {
        List<widget_entry> wlist = widget_entry.adaptList(list);
        Collections.sort(wlist, new Comparator<widget_entry>() { // from class: com.cerience.reader.app.WidgetTabOrder.1
            @Override // java.util.Comparator
            public int compare(widget_entry e1, widget_entry e2) {
                XYRect r1 = e1.widget.getUserRect();
                XYRect r2 = e2.widget.getUserRect();
                if (r1.f167y > r2.f167y) {
                    return -1;
                }
                return r1.f167y < r2.f167y ? 1 : 0;
            }
        });
        XYRect refRect = null;
        List<List<widget_entry>> rows = new ArrayList<>();
        while (wlist.size() > 0) {
            List<widget_entry> row = new ArrayList<>();
            Iterator<widget_entry> weIter = wlist.iterator();
            while (weIter.hasNext()) {
                widget_entry we = weIter.next();
                if (row.size() == 0) {
                    refRect = we.widget.getUserRect();
                    row.add(we);
                    weIter.remove();
                } else {
                    XYRect rect = we.widget.getUserRect();
                    int midptA = rect.f167y + (rect.height / 2);
                    int midptB = refRect.f167y + (refRect.height / 2);
                    boolean a = midptA > refRect.f167y && midptA < refRect.f167y + refRect.height;
                    boolean b = midptB > rect.f167y && midptB < rect.f167y + rect.height;
                    if (a || b) {
                        row.add(we);
                        weIter.remove();
                    } else {
                        rows.add(row);
                        row = null;
                        break;
                    }
                }
            }
            if (row != null) {
                rows.add(row);
            }
        }
        list.clear();
        for (List<widget_entry> weList : rows) {
            Iterator<widget_entry> it = weList.iterator();
            while (it.hasNext()) {
                list.add(it.next().widget);
            }
        }
    }

    private void sortByColumns(List<PdfWidgetAnnot> list) {
        List<widget_entry> wlist = widget_entry.adaptList(list);
        Collections.sort(wlist, new Comparator<widget_entry>() { // from class: com.cerience.reader.app.WidgetTabOrder.2
            @Override // java.util.Comparator
            public int compare(widget_entry e1, widget_entry e2) {
                XYRect r1 = e1.widget.getUserRect();
                XYRect r2 = e2.widget.getUserRect();
                if (r1.f166x < r2.f166x) {
                    return -1;
                }
                return r1.f166x > r2.f166x ? 1 : 0;
            }
        });
        XYRect refRect = null;
        List<List<widget_entry>> columns = new ArrayList<>();
        while (wlist.size() > 0) {
            List<widget_entry> column = new ArrayList<>();
            Iterator<widget_entry> weIter = wlist.iterator();
            while (weIter.hasNext()) {
                widget_entry we = weIter.next();
                if (column.size() == 0) {
                    refRect = we.widget.getUserRect();
                    column.add(we);
                    weIter.remove();
                } else {
                    XYRect rect = we.widget.getUserRect();
                    int midptA = rect.f166x + (rect.width / 2);
                    int midptB = refRect.f166x + (refRect.width / 2);
                    boolean a = midptA > refRect.f166x && midptA < refRect.f166x + refRect.width;
                    boolean b = midptB > rect.f166x && midptB < rect.f166x + rect.width;
                    if (a || b) {
                        column.add(we);
                        weIter.remove();
                    } else {
                        columns.add(column);
                        column = null;
                        break;
                    }
                }
            }
            if (column != null) {
                columns.add(column);
            }
        }
        list.clear();
        for (List<widget_entry> weList : columns) {
            Iterator<widget_entry> it = weList.iterator();
            while (it.hasNext()) {
                list.add(it.next().widget);
            }
        }
    }

    private static class widget_entry {
        PdfWidgetAnnot widget;

        private widget_entry() {
        }

        static List<widget_entry> adaptList(List<PdfWidgetAnnot> list) {
            List<widget_entry> entryList = new ArrayList<>();
            for (PdfWidgetAnnot widget : list) {
                widget_entry we = new widget_entry();
                we.widget = widget;
                entryList.add(we);
            }
            return entryList;
        }
    }
}
