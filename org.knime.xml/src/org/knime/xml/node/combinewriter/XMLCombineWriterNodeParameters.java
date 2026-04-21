/*
 * ------------------------------------------------------------------------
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
 *
 * History
 *   10.02.2011 (hofer): created
 */
package org.knime.xml.node.combinewriter;

import java.util.Arrays;
import java.util.Optional;

import org.knime.core.data.DataColumnSpec;
import org.knime.core.data.xml.XMLValue;
import org.knime.core.node.InvalidSettingsException;
import org.knime.core.node.NodeSettingsRO;
import org.knime.core.node.NodeSettingsWO;
import org.knime.node.parameters.NodeParameters;
import org.knime.node.parameters.NodeParametersInput;
import org.knime.node.parameters.Widget;
import org.knime.node.parameters.array.ArrayWidget;
import org.knime.node.parameters.array.ArrayWidget.ElementLayout;
import org.knime.node.parameters.layout.Layout;
import org.knime.node.parameters.layout.Section;
import org.knime.node.parameters.legacy.updates.ColumnNameAutoGuessValueProvider;
import org.knime.node.parameters.migration.LoadDefaultsForAbsentFields;
import org.knime.node.parameters.persistence.NodeParametersPersistor;
import org.knime.node.parameters.persistence.Persist;
import org.knime.node.parameters.persistence.Persistor;
import org.knime.node.parameters.updates.ParameterReference;
import org.knime.node.parameters.updates.ValueProvider;
import org.knime.node.parameters.updates.ValueReference;
import org.knime.node.parameters.widget.choices.ChoicesProvider;
import org.knime.node.parameters.widget.choices.util.ColumnSelectionUtil;
import org.knime.node.parameters.widget.choices.util.CompatibleColumnsProvider;
import org.knime.node.parameters.widget.file.FileSystemOption;
import org.knime.node.parameters.widget.file.FileWriterWidget;
import org.knime.node.parameters.widget.file.WithFileSystem;
import org.knime.node.parameters.widget.text.TextInputWidget;
import org.knime.node.parameters.widget.text.TextInputWidgetValidation.PatternValidation.IsNotBlankValidation;

/**
 * Node parameters for the XML Row Combine and Write node.
 *
 * @author Heiko Hofer
 * @author Jannik Semperowitsch, KNIME GmbH, Konstanz, Germany
 * @author AI Migration Pipeline v1.2
 */
@LoadDefaultsForAbsentFields
final class XMLCombineWriterNodeParameters implements NodeParameters {

    @Section(title = "Custom Attributes")
    interface CustomAttributesSection {
    }

    @Persist(configKey = XMLCombineWriterNodeSettings.INPUT_COLUMN)
    @Widget(title = "XML column",
        description = "Select the column containing the XML cells to be combined and written to the output file.")
    @ChoicesProvider(XMLColumnProvider.class)
    @ValueProvider(InputColumnProvider.class)
    @ValueReference(InputColumnRef.class)
    String m_inputColumn;

    static final class InputColumnRef implements ParameterReference<String> {
    }

    static final class XMLColumnProvider extends CompatibleColumnsProvider {

        protected XMLColumnProvider() {
            super(XMLValue.class);
        }

    }

    static final class InputColumnProvider extends ColumnNameAutoGuessValueProvider {

        protected InputColumnProvider() {
            super(InputColumnRef.class);
        }

        @Override
        protected Optional<DataColumnSpec> autoGuessColumn(final NodeParametersInput parametersInput) {
            return ColumnSelectionUtil.getLastCompatibleColumnOfFirstPort(parametersInput, XMLValue.class);

        }
    }

    @Persist(configKey = XMLCombineWriterNodeSettings.OUTPUT_FILE)
    @Widget(title = "Output file",
        description = "Enter the path to the output file where the combined XML document will be written.")
    @FileWriterWidget(fileExtension = "xml")
    @WithFileSystem(FileSystemOption.LOCAL)
    String m_outputFile;

    @Persist(configKey = XMLCombineWriterNodeSettings.OVERWRITE_EXISTING)
    @Widget(title = "Overwrite existing files",
        description = "If checked, an existing output file will be overwritten. "
            + "If unchecked, the node will fail if the output file already exists.")
    boolean m_overwriteExistingFiles;

    @Persist(configKey = XMLCombineWriterNodeSettings.ROOT_ELEMENT)
    @Widget(title = "Root element",
        description = "Enter the qualified name of the root element that will wrap all XML cells in the output file. "
            + "You may use a namespace prefix if the corresponding namespace is declared in the root element "
            + "attributes below (e.g. <tt>ns:root</tt>).")
    @TextInputWidget(patternValidation = IsNotBlankValidation.class)
    String m_rootElement;

    @Persistor(CustomAttributesPersistor.class)
    @Layout(CustomAttributesSection.class)
    @Widget(title = "Attributes of the root element",
        description = "Define the attributes to be added to the root element. "
            + "Use <tt>xmlns</tt> or <tt>xmlns:prefix</tt> as the name to declare XML namespaces.")
    @ArrayWidget(elementLayout = ElementLayout.HORIZONTAL_SINGLE_LINE, addButtonText = "Add attribute")
    NameValuePairSettings[] m_customAttributes = new NameValuePairSettings[0];

    static final class CustomAttributesPersistor implements NodeParametersPersistor<NameValuePairSettings[]> {

        private static final String[] EMPTY_STRING_ARRAY = new String[0];

        @Override
        public NameValuePairSettings[] load(final NodeSettingsRO settings) throws InvalidSettingsException {
            var names = settings.getStringArray(XMLCombineWriterNodeSettings.ATTRIBUTES, EMPTY_STRING_ARRAY);
            var values = settings.getStringArray(XMLCombineWriterNodeSettings.ATTRIBUTE_VALUES, EMPTY_STRING_ARRAY);
            if (names.length > values.length) {
                throw new InvalidSettingsException("The number of attribute names (" + names.length
                    + ") does not match the number of attribute values (" + values.length + ").");
            }
            var pairs = new NameValuePairSettings[names.length];
            for (var i = 0; i < names.length; i++) {
                pairs[i] = new NameValuePairSettings(names[i], values[i]);
            }
            return pairs;
        }

        @Override
        public void save(final NameValuePairSettings[] obj, final NodeSettingsWO settings) {
            settings.addStringArray(XMLCombineWriterNodeSettings.ATTRIBUTES,
                Arrays.stream(obj).map(pair -> pair.m_name).toArray(String[]::new));
            settings.addStringArray(XMLCombineWriterNodeSettings.ATTRIBUTE_VALUES,
                Arrays.stream(obj).map(pair -> pair.m_value).toArray(String[]::new));
        }

        @Override
        public String[][] getConfigPaths() {
            return new String[][]{{XMLCombineWriterNodeSettings.ATTRIBUTES},
                {XMLCombineWriterNodeSettings.ATTRIBUTE_VALUES}};
        }

    }

}
