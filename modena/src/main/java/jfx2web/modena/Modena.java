/*
 * Converted from modena.css of OpenJFX 25.
 * Copyright (c) 2009, 2025, Oracle and/or its affiliates. All rights reserved.
 * GNU General Public License version 2 only, with the "Classpath" exception as provided by Oracle.
 */
package jfx2web.modena;

import jfx2web.css.*;

/** All of modena that is converted so far, for the desktop and for checks. A web page takes only the modules of its controls. */
public final class Modena {
    private Modena() {}

    public static Sheet everything() {
        return Sheet.sheet(LabelCss.rules(), ButtonCss.rules(), TextInputCss.rules(), FxNativeCss.rules(), CheckBoxCss.rules(), RadioButtonCss.rules(),
            ToggleButtonCss.rules(), HyperlinkCss.rules(), SeparatorCss.rules(), ProgressBarCss.rules(), ProgressIndicatorCss.rules(), SliderCss.rules(),
            ChoiceBoxCss.rules(), ScrollBarCss.rules(), ScrollPaneCss.rules(), TextAreaCss.rules(), ListViewCss.rules(), SplitPaneCss.rules(),
            TabPaneCss.rules(), TitledPaneCss.rules(), AccordionCss.rules(), ToolBarCss.rules(), MenuButtonCss.rules(), ComboBoxCss.rules(), ContextMenuCss.rules(), MenuBarCss.rules(),
            TooltipCss.rules(), DialogCss.rules(), TableViewCss.rules(), TreeViewCss.rules(), TreeTableViewCss.rules(),
            ChartCss.rules(), AxisCss.rules(), ChartPlotCss.rules(), ScatterChartCss.rules(), LineChartCss.rules(), AreaChartCss.rules(),
            BubbleChartCss.rules(), BarChartCss.rules(), PieChartCss.rules(), SpinnerCss.rules(), DatePickerCss.rules(),
            ColorPickerCss.rules(), PaginationCss.rules(), HtmlEditorCss.rules());
    }
}
