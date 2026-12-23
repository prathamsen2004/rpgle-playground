import { useState } from 'react'
import {
  Activity,
  ChevronDown,
  ChevronRight,
  CircleHelp,
  Code2,
  Command,
  FileCode2,
  FileText,
  Folder,
  FolderOpen,
  GitBranch,
  Play,
  Search,
  Settings2,
  SunMoon,
  Terminal,
  PanelLeftClose,
  PanelRightClose,
  PanelBottomClose,
} from 'lucide-react'
import './App.css'
import RpgEditor from './features/editor/components/RpgEditor'
import {
  executeRpgProgram,
  type ExecuteResponse,
} from './features/execution/services/executionService'

type BottomTab = 'output' | 'problems' | 'terminal'

function App() {
  const [source, setSource] = useState('')
  const [execution, setExecution] = useState<ExecuteResponse | null>(null)
  const [executionError, setExecutionError] = useState<string | null>(null)
  const [isRunning, setIsRunning] = useState(false)
  const [activeTab, setActiveTab] = useState<BottomTab>('output')
  const [bottomCollapsed, setBottomCollapsed] = useState(false)

  const handleRun = async () => {
    if (isRunning) return

    setIsRunning(true)
    setExecution(null)
    setExecutionError(null)
    setActiveTab('output')

    try {
      const result = await executeRpgProgram(source)
      setExecution(result)

      if (!result.success || result.diagnostics.length > 0) {
        setActiveTab('problems')
      }
    } catch (error) {
      setExecutionError(
        error instanceof Error ? error.message : 'An unexpected execution error occurred.',
      )
      setActiveTab('problems')
    } finally {
      setIsRunning(false)
    }
  }

  const problemCount =
    (execution?.diagnostics.length ?? 0) + (executionError ? 1 : 0)

  return (
    <main className="ide-shell">
      <header className="topbar">
        <div className="brand">
          <div className="brand-mark"><Code2 size={19} /></div>
          <span>RPGLE <strong>Playground</strong></span>
          <span className="version-tag">BETA</span>
        </div>

        <div className="topbar-center">
          <span className="workspace-name">Domestic Flight Booking System</span>
          <span className="workspace-branch"><GitBranch size={13} /> main</span>
        </div>

        <div className="topbar-actions">
          <button className="icon-button" aria-label="Help"><CircleHelp size={17} /></button>
          <button className="icon-button" aria-label="Theme"><SunMoon size={17} /></button>
          <button className="icon-button" aria-label="Settings"><Settings2 size={17} /></button>
          <div className="avatar">P</div>
        </div>
      </header>

      <div className="ide-body">
        <aside className="explorer-panel">
          <div className="panel-heading">
            <span>EXPLORER</span>
            <button className="icon-button small" aria-label="Collapse explorer"><PanelLeftClose size={15} /></button>
          </div>

          <div className="workspace-tree">
            <div className="tree-root"><ChevronDown size={14} /><FolderOpen size={15} /> FLIGHT_BOOKING</div>
            <div className="tree-item"><ChevronRight size={13} /><Folder size={15} /> source</div>
            <div className="tree-item active"><span className="tree-indent" /><FileCode2 size={15} /> BOOKING.RPGLE</div>
            <div className="tree-item"><span className="tree-indent" /><FileCode2 size={15} /> CUSTOMER.RPGLE</div>
            <div className="tree-item"><span className="tree-indent" /><FileCode2 size={15} /> FLIGHT.RPGLE</div>
            <div className="tree-item"><ChevronRight size={13} /><Folder size={15} /> copybooks</div>
            <div className="tree-item"><ChevronRight size={13} /><Folder size={15} /> tests</div>
            <div className="tree-item"><span className="tree-indent" /><FileText size={15} /> README.md</div>
          </div>

          <div className="explorer-footer">
            <div><ChevronDown size={14} /> OUTLINE</div>
            <div><ChevronRight size={14} /> TIMELINE</div>
          </div>
        </aside>

        <section className="editor-workspace">
          <div className="editor-tabs">
            <div className="editor-tab active"><FileCode2 size={15} /> BOOKING.RPGLE <span className="tab-dot" /></div>
            <div className="editor-tab muted"><FileCode2 size={15} /> CUSTOMER.RPGLE</div>
            <div className="editor-tab-spacer" />
            <button className="icon-button small" aria-label="Editor actions"><PanelRightClose size={15} /></button>
          </div>

          <div className="editor-toolbar">
            <div className="breadcrumbs">source <ChevronRight size={13} /> BOOKING.RPGLE</div>
            <div className="editor-actions">
              <span className="language-label">RPGLE Â· Free Format</span>
              <button
                className="run-button"
                onClick={handleRun}
                disabled={isRunning}
              >
                <Play size={14} fill="currentColor" />
                {isRunning ? 'Running...' : 'Run Program'}
              </button>
            </div>
          </div>

          <div className="editor-placeholder">
            <RpgEditor onChange={setSource} />
          </div>

          <div className="editor-status">
            <div>
              <span className="status-dot" />
              {isRunning ? 'Executing' : execution?.success ? 'Execution successful' : executionError || (execution ? 'Execution failed' : 'Ready')}
            </div>
            <div>RPGLE</div>
            <div>UTF-8</div>
            <div>Spaces: 4</div>
            <div>Ln 1, Col 1</div>
          </div>
        </section>

        <aside className="outline-panel">
          <div className="panel-heading">
            <span>PROGRAM OUTLINE</span>
            <button className="icon-button small" aria-label="Collapse outline"><PanelRightClose size={15} /></button>
          </div>
          <div className="outline-content">
            <div className="outline-empty"><Command size={22} /><p>No symbols detected</p><span>Program procedures and declarations will appear here.</span></div>
          </div>
          <div className="outline-section">
            <div className="panel-heading"><span>SYMBOLS</span><Search size={14} /></div>
            <p className="muted-message">Symbols will appear after parsing.</p>
          </div>
        </aside>
      </div>

      <section className={`bottom-panel ${bottomCollapsed ? 'collapsed' : ''}`}>
        <div className="bottom-tabs">
          <button
            className={`bottom-tab ${activeTab === 'output' ? 'active' : ''}`}
            onClick={() => {
              setActiveTab('output')
              setBottomCollapsed(false)
            }}
          >
            <Terminal size={14} /> OUTPUT
          </button>

          <button
            className={`bottom-tab ${activeTab === 'problems' ? 'active' : ''}`}
            onClick={() => {
              setActiveTab('problems')
              setBottomCollapsed(false)
            }}
          >
            PROBLEMS <span className="count-badge">{problemCount}</span>
          </button>

          <button
            className={`bottom-tab ${activeTab === 'terminal' ? 'active' : ''}`}
            onClick={() => {
              setActiveTab('terminal')
              setBottomCollapsed(false)
            }}
          >
            TERMINAL
          </button>

          <div className="bottom-tab-spacer" />

          <button
            className="icon-button small"
            aria-label={bottomCollapsed ? 'Expand bottom panel' : 'Collapse bottom panel'}
            onClick={() => setBottomCollapsed((collapsed) => !collapsed)}
          >
            <PanelBottomClose size={15} />
          </button>
        </div>

        {!bottomCollapsed && (
          <div className="output-content">
            {activeTab === 'output' && (
              <>
                <Activity size={16} />
                {isRunning ? (
                  <span>Executing RPGLE program...</span>
                ) : execution ? (
                  <div>
                    <div>{execution.success ? 'Program executed successfully.' : 'Program execution failed.'}</div>
                    {execution.output.length > 0 ? (
                      <pre>{execution.output.join('\n')}</pre>
                    ) : (
                      <span className="output-hint">No output returned by the program.</span>
                    )}
                    <span className="output-hint">Execution time: {execution.executionTimeMs} ms</span>
                  </div>
                ) : executionError ? (
                  <span>{executionError}</span>
                ) : (
                  <>
                    <span>Execution output will appear here.</span>
                    <span className="output-hint">Run your RPGLE program to get started.</span>
                  </>
                )}
              </>
            )}

            {activeTab === 'problems' && (
              <div>
                {executionError && <p>{executionError}</p>}
                {execution?.diagnostics.map((diagnostic, index) => (
                  <p key={`${diagnostic.category}-${index}`}>
                    [{diagnostic.category}] {diagnostic.message}
                    {diagnostic.line != null && ` â€” Line ${diagnostic.line}`}
                    {diagnostic.column != null && `, Column ${diagnostic.column}`}
                  </p>
                ))}
                {!executionError && problemCount === 0 && (
                  <span>No problems detected.</span>
                )}
              </div>
            )}

            {activeTab === 'terminal' && (
              <span className="output-hint">
                Terminal integration is not available yet.
              </span>
            )}
          </div>
        )}
      </section>

      <footer className="statusbar">
        <div>
          <GitBranch size={13} /> main <span>0 changes</span>
        </div>
        <div className="statusbar-right">
          <a
            href="https://www.linkedin.com/in/pratham-sen-929a94256/"
            target="_blank"
            rel="noopener noreferrer"
          >
            Developed by Pratham Sen <Code2 size={12} />
          </a>
          <a
            href="https://www.linkedin.com/in/aakash-sarathe-36908b1a7/"
            target="_blank"
            rel="noopener noreferrer"
          >
            Mentored by Aakash Sarathe <Code2 size={12} />
          </a>
        </div>
      </footer>
    </main>
  )
}

export default App


