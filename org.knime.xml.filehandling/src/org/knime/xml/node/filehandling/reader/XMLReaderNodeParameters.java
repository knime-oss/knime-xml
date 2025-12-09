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

package org.knime.xml.node.filehandling.reader;

import java.util.List;
import java.util.function.Supplier;

import org.knime.base.node.io.filehandling.webui.reader2.AppendFilePathColumnParameters;
import org.knime.base.node.io.filehandling.webui.reader2.MaxNumberOfRowsParameters;
import org.knime.base.node.io.filehandling.webui.reader2.ReaderLayout;
import org.knime.base.node.io.filehandling.webui.reader2.SkipFirstDataRowsParameters;
import org.knime.core.node.InvalidSettingsException;
import org.knime.core.node.NodeSettingsRO;
import org.knime.core.node.NodeSettingsWO;
import org.knime.core.webui.node.dialog.defaultdialog.internal.file.FileReaderWidget;
import org.knime.core.webui.node.dialog.defaultdialog.internal.file.MultiFileSelectionMode;
import org.knime.core.webui.node.dialog.defaultdialog.internal.file.MultiFileSelectionWidget;
import org.knime.core.webui.node.dialog.defaultdialog.internal.persistence.ArrayPersistor;
import org.knime.core.webui.node.dialog.defaultdialog.internal.persistence.ElementFieldPersistor;
import org.knime.core.webui.node.dialog.defaultdialog.internal.persistence.PersistArray;
import org.knime.core.webui.node.dialog.defaultdialog.internal.persistence.PersistArrayElement;
import org.knime.core.webui.node.dialog.defaultdialog.internal.widget.PersistWithin;
import org.knime.core.webui.node.dialog.defaultdialog.util.updates.StateComputationFailureException;
import org.knime.filehandling.core.util.SettingsUtils;
import org.knime.node.parameters.NodeParameters;
import org.knime.node.parameters.NodeParametersInput;
import org.knime.node.parameters.Widget;
import org.knime.node.parameters.array.ArrayWidget;
import org.knime.node.parameters.layout.After;
import org.knime.node.parameters.layout.Before;
import org.knime.node.parameters.layout.Inside;
import org.knime.node.parameters.layout.Layout;
import org.knime.node.parameters.layout.Section;
import org.knime.node.parameters.migration.LoadDefaultsForAbsentFields;
import org.knime.node.parameters.persistence.NodeParametersPersistor;
import org.knime.node.parameters.persistence.Persist;
import org.knime.node.parameters.persistence.Persistor;
import org.knime.node.parameters.persistence.legacy.LegacyMultiFileSelection;
import org.knime.node.parameters.updates.Effect;
import org.knime.node.parameters.updates.Effect.EffectType;
import org.knime.node.parameters.updates.ParameterReference;
import org.knime.node.parameters.updates.StateProvider;
import org.knime.node.parameters.updates.ValueReference;
import org.knime.node.parameters.updates.util.BooleanReference;
import org.knime.node.parameters.widget.text.TextInputWidget;
import org.knime.node.parameters.widget.text.TextInputWidgetValidation.PatternValidation;
import org.knime.node.parameters.widget.text.TextInputWidgetValidation.PatternValidation.IsNotEmptyValidation;
import org.knime.node.parameters.widget.text.util.ColumnNameValidationUtils.ColumnNameValidation;

/**
 * Node parameters for XML Reader.
 *
 * @author Paul Baernreuther, KNIME GmbH, Germany
 * @author AI Migration Pipeline v1.2
 */
@LoadDefaultsForAbsentFields
@SuppressWarnings("restriction")
@Layout(ReaderLayout.class)
class XMLReaderNodeParameters implements NodeParameters {

    @PersistWithin(SettingsUtils.CFG_SETTINGS_TAB)
    @Persist(configKey = "file_selection")
    @MultiFileSelectionWidget({MultiFileSelectionMode.FILE, MultiFileSelectionMode.FILES_IN_FOLDERS})
    @FileReaderWidget(fileExtensions = {"xml", "xml.gz"})
    LegacyMultiFileSelection m_fileSelection = new LegacyMultiFileSelection(MultiFileSelectionMode.FILE);

    @PersistWithin(SettingsUtils.CFG_SETTINGS_TAB)
    @Persist(configKey = XMLMultiTableReadConfigSerializer.CFG_COLUMN_NAME)
    @Widget(title = "Output column name", description = "Name of the output column.")
    @TextInputWidget(patternValidation = ColumnNameValidation.class)
    String m_outputColumnName = XMLMultiTableReadConfigSerializer.DEFAULT_OUTPUT_COLUMN_NAME;

    @Section(title = "XPath Query")
    @Inside(ReaderLayout.class)
    interface XPathSection {
    }

    @PersistWithin(SettingsUtils.CFG_SETTINGS_TAB)
    @Persist(configKey = XMLMultiTableReadConfigSerializer.CFG_USE_XPATH_FILTER)
    @Widget(title = "Use XPath filter",
        description = "Enable XPath filtering to extract specific elements from the XML document.")
    @ValueReference(UseXPathFilterRef.class)
    @Layout(XPathSection.class)
    boolean m_useXPathFilter;

    static final class UseXPathFilterRef implements BooleanReference {
    }

    @PersistWithin(SettingsUtils.CFG_SETTINGS_TAB)
    @Persist(configKey = XMLMultiTableReadConfigSerializer.CFG_XPATH)
    @Widget(title = "XPath query", description = """
            Only nodes of the document which match this XPath query will be
            read. Each matching node is read in a single data cell.

            Note that XPath requires to explicitly denote namespaces. E.g. to
            read only the body of a XHTML document you can use the XPath query:
            /dns:html/dns:body
            where dns is the prefix of the namespace defined in the
            Namespaces elements.

            A limited XPath syntax is supported. Only absolute paths to
            nodes can be defined. Among the XPath operators the |-Operator
            is supported. It can be used to read for example the head and the body of
            a XHTML document in single cells:
            /dns:html/dns:head | /dns:html/dns:body""")
    @Effect(predicate = UseXPathFilterRef.class, type = EffectType.SHOW)
    @Layout(XPathSection.class)
    String m_xPath = "";

    @PersistWithin(SettingsUtils.CFG_SETTINGS_TAB)
    @Persist(configKey = XMLMultiTableReadConfigSerializer.CFG_FAIL_IF_NOT_FOUND)
    @Widget(title = "Fail if XPath not found", description = """
            If checked, execution will fail if no match is found for the given XPath in any of the files.
            If unchecked and not found, the result will be an empty table.
                    """)
    @Effect(predicate = UseXPathFilterRef.class, type = EffectType.SHOW)
    @Layout(XPathSection.class)
    boolean m_failIfNotFound;

    @Section(title = "Namespaces", description = NAMESPACES_DESCRIPTION)
    @Effect(predicate = UseXPathFilterRef.class, type = EffectType.SHOW)
    @After(XPathSection.class)
    @Before(ReaderLayout.MultipleFileHandling.class)
    @Before(ReaderLayout.DataArea.class)
    @Inside(ReaderLayout.class)
    interface NamespaceSection {

    }

    static final String NAMESPACES_DESCRIPTION = """
                The prefixes and the namespaces used in the XPath query. For
                example when querying XHTML documents with the XPath Query:<br/>
                <i>//pre:h1</i><br/>
                the following namespace must be defined:
                <br/>
                Prefix: <i>pre</i>
                <br/>
                Namespace: <i>http://www.w3.org/1999/xhtml</i>
                <br/>
            """;

    @PersistWithin(SettingsUtils.CFG_SETTINGS_TAB)
    @Widget(title = "Namespaces", description = NAMESPACES_DESCRIPTION)
    @ArrayWidget(addButtonText = "Add Namespace", elementTitle = "Namespace", showSortButtons = false)
    @PersistArray(NamespaceArrayPersistor.class)
    @Effect(predicate = UseXPathFilterRef.class, type = EffectType.SHOW)
    @Layout(NamespaceSection.class)
    NamespaceEntry[] m_namespaces = new NamespaceEntry[0];

    @PersistWithin(SettingsUtils.CFG_SETTINGS_TAB)
    @Persist(configKey = XMLMultiTableReadConfigSerializer.CFG_USE_ROOTS_NS)
    @Widget(title = "Incorporate namespace of the root element", description = """
            <p>This option is useful when you do not have the default
            namespace of your document at hand.</p>
            <p>If checked, the namespace of the root element is added to the
            <b>Namespaces</b> table during runtime.
            </p>
                        """)
    @ValueReference(UseRootNS.class)
    @Layout(NamespaceSection.class)
    boolean m_incorporateRootNamespace = true;

    static final class UseRootNS implements BooleanReference {
    }

    @PersistWithin(SettingsUtils.CFG_SETTINGS_TAB)
    @Persist(configKey = XMLMultiTableReadConfigSerializer.CFG_ROOTS_NS_PREFIX)
    @Widget(title = "Prefix of root's namespace", description = "<p>Define a prefix for the " //
        + "root namespace in case it is incorporated.</p>" //
        + "<p>For the example of XHTML documents the namespace of the root " //
        + "element is http://www.w3.org/1999/xhtml so that with the " //
        + "root's prefix of <i>dns</i> you can leave" //
        + "the <b>Namespaces</b> table empty.</p>")
    @ValueReference(RootsNamespacePrefixRef.class)
    @Layout(NamespaceSection.class)
    @Effect(predicate = UseRootNS.class, type = EffectType.SHOW)
    String m_rootNamespacePrefix = "dns";

    interface RootsNamespacePrefixRef extends ParameterReference<String> {
    }

    @PersistWithin(SettingsUtils.CFG_SETTINGS_TAB)
    @Persistor(AppendFilePathColumnPersistor.class)
    AppendFilePathColumnParameters m_appendFilePathColumnParameters = new AppendFilePathColumnParameters();

    @PersistWithin(XMLMultiTableReadConfigSerializer.CFG_LIMIT_ROWS_TAB)
    @Persistor(SkipFirstDataRowsPersistor.class)
    SkipFirstDataRowsParameters m_skipFirstRowsParameters = new SkipFirstDataRowsParameters();

    @PersistWithin(XMLMultiTableReadConfigSerializer.CFG_LIMIT_ROWS_TAB)
    @Persistor(MaxNumberOfRowsPersistor.class)
    MaxNumberOfRowsParameters m_maxNumberOfRowsParameters = new MaxNumberOfRowsParameters();

    static class NamespaceEntry implements NodeParameters {
        @Widget(title = "Prefix", description = "The namespace prefix.")
        @PersistArrayElement(NamespacePrefixPersistor.class)
        @TextInputWidget(placeholder = "e.g., dns", minLengthValidation = IsNotEmptyValidation.class,
            patternValidationProvider = NotTheRootNamespace.class)
        String m_prefix = "";

        static final class NotTheRootNamespace implements StateProvider<PatternValidation> {

            private Supplier<Boolean> m_useRootNS;

            private Supplier<String> m_rootNamespacePrefix;

            @Override
            public void init(final StateProviderInitializer initializer) {
                initializer.computeAfterOpenDialog();
                m_useRootNS = initializer.computeFromValueSupplier(UseRootNS.class);
                m_rootNamespacePrefix = initializer.computeFromValueSupplier(RootsNamespacePrefixRef.class);
            }

            @Override
            public PatternValidation computeState(final NodeParametersInput parametersInput)
                throws StateComputationFailureException {
                final var useRootNS = m_useRootNS.get().booleanValue();
                if (!useRootNS) {
                    return null;
                }
                final var rootNSPrefix = m_rootNamespacePrefix.get();
                return new PatternValidation() {

                    @Override
                    protected String getPattern() {
                        return String.format("^(?!%s$).*$", rootNSPrefix);
                    }

                    @Override
                    public String getErrorMessage() {
                        return "This prefix is currently reserved for the root element's namespace.";
                    }

                };
            }

        }

        @Widget(title = "Namespace", description = "The namespace URI.")
        @PersistArrayElement(NamespaceURIPersistor.class)
        @TextInputWidget(placeholder = "e.g., http://www.w3.org/1999/xhtml")
        String m_namespace = "";
    }

    // --- PERSISTORS ---

    static final class NamespaceArrayPersistor implements ArrayPersistor<Integer, NamespaceEntry> {

        @Override
        public int getArrayLength(final NodeSettingsRO nodeSettings) {
            final var prefixes =
                nodeSettings.getStringArray(XMLMultiTableReadConfigSerializer.CFG_NS_PREFIXES, new String[0]);
            return prefixes.length;
        }

        @Override
        public Integer createElementLoadContext(final int index) {
            return index;
        }

        @Override
        public NamespaceEntry createElementSaveDTO(final int index) {
            return new NamespaceEntry();
        }

        @Override
        public void save(final List<NamespaceEntry> savedElements, final NodeSettingsWO nodeSettings) {
            final var prefixes = new String[savedElements.size()];
            final var namespaces = new String[savedElements.size()];
            for (int i = 0; i < savedElements.size(); ++i) {
                prefixes[i] = savedElements.get(i).m_prefix;
                namespaces[i] = savedElements.get(i).m_namespace;
            }
            nodeSettings.addStringArray(XMLMultiTableReadConfigSerializer.CFG_NS_PREFIXES, prefixes);
            nodeSettings.addStringArray(XMLMultiTableReadConfigSerializer.CFG_NAMESPACES, namespaces);
        }

    }

    static final class NamespacePrefixPersistor implements ElementFieldPersistor<String, Integer, NamespaceEntry> {

        @Override
        public String load(final NodeSettingsRO nodeSettings, final Integer loadContext)
            throws InvalidSettingsException {
            final var prefixes =
                nodeSettings.getStringArray(XMLMultiTableReadConfigSerializer.CFG_NS_PREFIXES, new String[0]);
            return loadContext < prefixes.length ? prefixes[loadContext] : "";
        }

        @Override
        public void save(final String param, final NamespaceEntry saveDTO) {
            saveDTO.m_prefix = param;
        }

        @Override
        public String[][] getConfigPaths() {
            return new String[][]{{XMLMultiTableReadConfigSerializer.CFG_NS_PREFIXES}};
        }

    }

    static final class NamespaceURIPersistor implements ElementFieldPersistor<String, Integer, NamespaceEntry> {

        @Override
        public String load(final NodeSettingsRO nodeSettings, final Integer loadContext)
            throws InvalidSettingsException {
            final var namespaces =
                nodeSettings.getStringArray(XMLMultiTableReadConfigSerializer.CFG_NAMESPACES, new String[0]);
            return loadContext < namespaces.length ? namespaces[loadContext] : "";
        }

        @Override
        public void save(final String param, final NamespaceEntry saveDTO) {
            saveDTO.m_namespace = param;
        }

        @Override
        public String[][] getConfigPaths() {
            return new String[][]{{XMLMultiTableReadConfigSerializer.CFG_NAMESPACES}};
        }

    }

    static final class AppendFilePathColumnPersistor
        implements NodeParametersPersistor<AppendFilePathColumnParameters> {

        @Override
        public AppendFilePathColumnParameters load(final NodeSettingsRO nodeSettings) throws InvalidSettingsException {
            final boolean appendColumn =
                nodeSettings.getBoolean(XMLMultiTableReadConfigSerializer.CFG_APPEND_PATH_COLUMN);
            if (appendColumn) {
                final String columnName =
                    nodeSettings.getString(XMLMultiTableReadConfigSerializer.CFG_PATH_COLUMN_NAME);
                return new AppendFilePathColumnParameters(columnName);
            } else {
                return new AppendFilePathColumnParameters();
            }
        }

        @Override
        public void save(final AppendFilePathColumnParameters param, final NodeSettingsWO nodeSettings) {
            nodeSettings.addBoolean(XMLMultiTableReadConfigSerializer.CFG_APPEND_PATH_COLUMN,
                param.getAppendPathColumn().isPresent());
            nodeSettings.addString(XMLMultiTableReadConfigSerializer.CFG_PATH_COLUMN_NAME,
                param.getAppendPathColumn().orElse(""));
        }

        @Override
        public String[][] getConfigPaths() {
            return new String[][]{{XMLMultiTableReadConfigSerializer.CFG_APPEND_PATH_COLUMN},
                {XMLMultiTableReadConfigSerializer.CFG_PATH_COLUMN_NAME}};
        }
    }

    static final class SkipFirstDataRowsPersistor implements NodeParametersPersistor<SkipFirstDataRowsParameters> {

        @Override
        public SkipFirstDataRowsParameters load(final NodeSettingsRO nodeSettings) throws InvalidSettingsException {
            final boolean skipRows = nodeSettings.getBoolean(XMLMultiTableReadConfigSerializer.CFG_SKIP_DATA_ROWS);
            if (skipRows) {
                final long numRowsToSkip =
                    nodeSettings.getLong(XMLMultiTableReadConfigSerializer.CFG_NUMBER_OF_ROWS_TO_SKIP);
                return new SkipFirstDataRowsParameters(numRowsToSkip);
            } else {
                return new SkipFirstDataRowsParameters();
            }
        }

        @Override
        public void save(final SkipFirstDataRowsParameters param, final NodeSettingsWO nodeSettings) {
            nodeSettings.addBoolean(XMLMultiTableReadConfigSerializer.CFG_SKIP_DATA_ROWS,
                param.getSkipFirstDataRows() > 0);
            nodeSettings.addLong(XMLMultiTableReadConfigSerializer.CFG_NUMBER_OF_ROWS_TO_SKIP,
                param.getSkipFirstDataRows());
        }

        @Override
        public String[][] getConfigPaths() {
            return new String[][]{{XMLMultiTableReadConfigSerializer.CFG_SKIP_DATA_ROWS},
                {XMLMultiTableReadConfigSerializer.CFG_NUMBER_OF_ROWS_TO_SKIP}};
        }
    }

    static final class MaxNumberOfRowsPersistor implements NodeParametersPersistor<MaxNumberOfRowsParameters> {

        @Override
        public MaxNumberOfRowsParameters load(final NodeSettingsRO nodeSettings) throws InvalidSettingsException {
            final boolean limitRows = nodeSettings.getBoolean(XMLMultiTableReadConfigSerializer.CFG_LIMIT_DATA_ROWS);
            if (limitRows) {
                final long maxRows = nodeSettings.getLong(XMLMultiTableReadConfigSerializer.CFG_MAX_ROWS);
                return new MaxNumberOfRowsParameters(maxRows);
            } else {
                return new MaxNumberOfRowsParameters();
            }
        }

        @Override
        public void save(final MaxNumberOfRowsParameters param, final NodeSettingsWO nodeSettings) {
            nodeSettings.addBoolean(XMLMultiTableReadConfigSerializer.CFG_LIMIT_DATA_ROWS,
                param.getMaximumNumberOfRows().isPresent());
            nodeSettings.addLong(XMLMultiTableReadConfigSerializer.CFG_MAX_ROWS,
                param.getMaximumNumberOfRows().orElse(0L));
        }

        @Override
        public String[][] getConfigPaths() {
            return new String[][]{{XMLMultiTableReadConfigSerializer.CFG_LIMIT_DATA_ROWS},
                {XMLMultiTableReadConfigSerializer.CFG_MAX_ROWS}};
        }
    }

}
