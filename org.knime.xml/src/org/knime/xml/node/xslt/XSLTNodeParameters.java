/*
 * ------------------------------------------------------------------------
 *
 *  Copyright by KNIME AG, Zurich, Switzerland
 *  Website: http://www.knime.com; Email: contact@knime.com
 *
 *  This program is free software; you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License, Version 3, as
 *  published by the Free Software Foundation.
 *
 *  This program is distributed in the hope that it will be useful, but
 *  WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with this program; if not, see <http://www.gnu.org/licenses>.
 *
 *  Additional permission under GNU GPL version 3 section 7:
 *
 *  KNIME interoperates with ECLIPSE solely via ECLIPSE's plug-in APIs.
 *  Hence, KNIME and ECLIPSE are both independent programs and are not
 *  derived from each other. Should, however, the interpretation of the
 *  GNU GPL Version 3 ("License") under any applicable laws result in
 *  KNIME and ECLIPSE being a combined program, KNIME AG herewith grants
 *  you the additional permission to use and propagate KNIME together with
 *  ECLIPSE with only the license terms in place for ECLIPSE applying to
 *  ECLIPSE and the GNU GPL Version 3 applying for KNIME, provided the
 *  license terms of ECLIPSE themselves allow for the respective use and
 *  propagation of ECLIPSE together with KNIME.
 *
 *  Additional permission relating to nodes for KNIME that extend the Node
 *  Extension (and in particular that are based on subclasses of NodeModel,
 *  NodeDialog, and NodeView) and that only interoperate with KNIME through
 *  standard APIs ("Nodes"):
 *  Nodes are deemed to be separate and independent programs and to not be
 *  covered works.  Notwithstanding anything to the contrary in the
 *  License, the License does not apply to Nodes, you are not required to
 *  license Nodes under the License, and you are granted a license to
 *  prepare and propagate Nodes, in each case even if such Nodes are
 *  propagated with or for interoperation with KNIME.  The owner of a Node
 *  may freely choose the license terms applicable to such Node, including
 *  when such Node is propagated with or for interoperation with KNIME.
 * ------------------------------------------------------------------------
 */

package org.knime.xml.node.xslt;

import org.knime.core.data.DataColumnSpec;
import org.knime.core.data.xml.XMLValue;
import org.knime.node.parameters.NodeParameters;
import org.knime.node.parameters.NodeParametersInput;
import org.knime.node.parameters.Widget;
import org.knime.node.parameters.legacy.updates.ColumnNameAutoGuessValueProvider;
import org.knime.node.parameters.migration.LoadDefaultsForAbsentFields;
import org.knime.node.parameters.persistence.Persist;
import org.knime.node.parameters.updates.ParameterReference;
import org.knime.node.parameters.updates.ValueProvider;
import org.knime.node.parameters.updates.ValueReference;
import org.knime.node.parameters.widget.choices.ChoicesProvider;
import org.knime.node.parameters.widget.choices.util.ColumnSelectionUtil;
import org.knime.node.parameters.widget.choices.util.CompatibleColumnsProvider;
import org.knime.node.parameters.widget.text.TextInputWidget;
import org.knime.node.parameters.widget.text.TextInputWidgetValidation.PatternValidation.IsNotBlankValidation;

/**
 * Node parameters for XSLT.
 *
 * @author Jannik Semperowitsch, KNIME GmbH, Konstanz, Germany
 * @author AI Migration Pipeline v1.2
 */
@LoadDefaultsForAbsentFields
final class XSLTNodeParameters implements NodeParameters {

    @Widget(title = "XML column",
        description = "The column containing the XML cells to which the XSLT stylesheets will be applied.")
    @ChoicesProvider(XMLColumnsProvider.class)
    @ValueReference(InputColumnRef.class)
    @ValueProvider(InputColumnDefaultProvider.class)
    @Persist(configKey = XSLTNodeSettings.INPUT_COLUMN)
    String m_inputColumn;

    interface InputColumnRef extends ParameterReference<String> {
    }

    static final class XMLColumnsProvider extends CompatibleColumnsProvider {
        XMLColumnsProvider() {
            super(XMLValue.class);
        }
    }

    static final class InputColumnDefaultProvider extends ColumnNameAutoGuessValueProvider {
        protected InputColumnDefaultProvider() {
            super(InputColumnRef.class);
        }

        @Override
        protected java.util.Optional<DataColumnSpec> autoGuessColumn(final NodeParametersInput parametersInput) {
            return ColumnSelectionUtil.getFirstCompatibleColumn(parametersInput, 0, XMLValue.class);
        }
    }

    @Widget(title = "Stylesheet column",
        description = "The column containing the XSLT stylesheets. Each stylesheet will be applied to every XML cell "
            + "in the XML column, resulting in a collection cell per row (one result per stylesheet).")
    @ChoicesProvider(XSLTColumnsProvider.class)
    @ValueReference(XsltColumnRef.class)
    @ValueProvider(XsltColumnDefaultProvider.class)
    @Persist(configKey = XSLTNodeSettings.XSLT_COLUMN)
    String m_xsltColumn;

    interface XsltColumnRef extends ParameterReference<String> {
    }

    static final class XSLTColumnsProvider extends CompatibleColumnsProvider {
        XSLTColumnsProvider() {
            super(XMLValue.class);
        }

        @Override
        public int getInputTableIndex(final NodeParametersInput parametersInput) {
            return 1;
        }
    }

    static final class XsltColumnDefaultProvider extends ColumnNameAutoGuessValueProvider {
        protected XsltColumnDefaultProvider() {
            super(XsltColumnRef.class);
        }

        @Override
        protected java.util.Optional<DataColumnSpec> autoGuessColumn(final NodeParametersInput parametersInput) {
            return ColumnSelectionUtil.getFirstCompatibleColumn(parametersInput, 1, XMLValue.class);
        }
    }

    @Widget(title = "Use first stylesheet only",
        description = "If checked, only the first stylesheet of the XSLT stylesheet column is applied. "
            + "The output column will contain simple cells instead of collection cells.")
    @Persist(configKey = XSLTNodeSettings.USE_FIRST_STYLESHEET_ONLY)
    boolean m_useFirstStylesheetOnly = true;

    @Widget(title = "Remove source column",
        description = "If checked, the XML input column does not appear in the output table.")
    @Persist(configKey = XSLTNodeSettings.REMOVE_INPUT_COLUMN)
    boolean m_removeInputColumn;

    @Widget(title = "New column name",
        description = "The name of the new output column that will contain the transformation results.")
    @TextInputWidget(patternValidation = IsNotBlankValidation.class)
    @Persist(configKey = XSLTNodeSettings.NEW_COLUMN)
    String m_newColumn;

    @Widget(title = "Output is XML", description =
        "If checked, the output cells will be XML cells. Otherwise, the output cells will be string cells.")
    @Persist(configKey = XSLTNodeSettings.OUTPUT_IS_XML)
    boolean m_outputIsXML;

}