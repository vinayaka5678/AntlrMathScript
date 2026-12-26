import React, { useState } from 'react';
import {
  FileCode2,
  Braces,
  Network,
  GitFork,
  ShieldCheck,
  TerminalSquare,
  PlayCircle,
  CheckCircle2,
  XCircle,
  AlertTriangle,
  Copy,
  Check,
  Search
} from 'lucide-react';
import TreeVisualizer from './TreeVisualizer.jsx';

export const STAGE_TABS = [
  { id: 'source', label: 'Source Code', icon: FileCode2 },
  { id: 'tokens', label: 'Tokens', icon: Braces },
  { id: 'parseTree', label: 'Parse Tree', icon: Network },
  { id: 'ast', label: 'AST', icon: GitFork },
  { id: 'semantic', label: 'Semantic Analysis', icon: ShieldCheck },
  { id: 'tac', label: 'Intermediate Code', icon: TerminalSquare },
  { id: 'output', label: 'Output', icon: PlayCircle }
];

function getTokenColorClass(type) {
  if (type === 'LET' || type === 'PRINT') return 'tok-keyword';
  if (type === 'IDENTIFIER') return 'tok-ident';
  if (type === 'NUMBER') return 'tok-number';
  if (['PLUS', 'MINUS', 'MUL', 'DIV', 'MOD', 'POW', 'ASSIGN'].includes(type)) return 'tok-op';
  return 'tok-punct';
}

function highlightTacLine(line) {
  const parts = line.split(/(\bt\d+\b|\bPRINT\b|[=+\-*/%^])/g);
  return parts.map((part, idx) => {
    if (/^t\d+$/.test(part)) {
      return (
        <span key={idx} className="tac-temp">
          {part}
        </span>
      );
    }
    if (part === 'PRINT') {
      return (
        <span key={idx} className="tac-keyword">
          {part}
        </span>
      );
    }
    if (/^[=+\-*/%^]$/.test(part)) {
      return (
        <span key={idx} className="tac-op">
          {part}
        </span>
      );
    }
    return <span key={idx}>{part}</span>;
  });
}

export default function StageTabs({
  activeTab,
  onSelectTab,
  sourceCode,
  result
}) {
  const [tokenQuery, setTokenQuery] = useState('');
  const [copiedTac, setCopiedTac] = useState(false);

  const handleCopyTac = async () => {
    if (!result?.tac?.length) return;
    try {
      await navigator.clipboard.writeText(result.tac.join('\n'));
      setCopiedTac(true);
      setTimeout(() => setCopiedTac(false), 1600);
    } catch {
      // Clipboard may be blocked in some contexts
    }
  };

  const renderSourceTab = () => {
    const code = result?.sourceCode ?? sourceCode;
    const lines = code.split('\n');
    const statementCount = (code.match(/;/g) || []).length;
    return (
      <div className="stage-section">
        <div className="metric-row">
          <div className="metric-card">
            <span className="metric-label">Lines</span>
            <span className="metric-value">{lines.length}</span>
          </div>
          <div className="metric-card">
            <span className="metric-label">Characters</span>
            <span className="metric-value">{code.length}</span>
          </div>
          <div className="metric-card">
            <span className="metric-label">Statements</span>
            <span className="metric-value">{statementCount}</span>
          </div>
          <div className="metric-card">
            <span className="metric-label">Tokens</span>
            <span className="metric-value">{result ? result.tokens.length : '—'}</span>
          </div>
        </div>
        <div className="code-view">
          {lines.map((line, idx) => (
            <div key={idx} className="code-view-line">
              <span className="code-view-num">{idx + 1}</span>
              <span className="code-view-text">{line || ' '}</span>
            </div>
          ))}
        </div>
      </div>
    );
  };

  const renderTokensTab = () => {
    if (!result) {
      return <div className="empty-stage">Click Compile to generate tokens using ANTLR4 MathScriptLexer.</div>;
    }
    const tokens = result.tokens || [];
    const filtered = tokenQuery.trim()
      ? tokens.filter(
          (t) =>
            t.type.toLowerCase().includes(tokenQuery.toLowerCase()) ||
            t.lexeme.toLowerCase().includes(tokenQuery.toLowerCase())
        )
      : tokens;

    return (
      <div className="stage-section">
        <div className="stage-toolbar">
          <div className="search-box">
            <Search size={14} />
            <input
              type="text"
              placeholder="Filter tokens by type or lexeme..."
              value={tokenQuery}
              onChange={(e) => setTokenQuery(e.target.value)}
            />
          </div>
          <span className="stage-count">
            Showing {filtered.length} of {tokens.length} tokens
          </span>
        </div>

        <div className="table-scroll">
          <table className="data-table">
            <thead>
              <tr>
                <th>#</th>
                <th>Token Type</th>
                <th>Lexeme</th>
                <th>Line</th>
                <th>Column</th>
              </tr>
            </thead>
            <tbody>
              {filtered.length === 0 ? (
                <tr>
                  <td colSpan={5} className="table-empty">
                    No tokens match your filter.
                  </td>
                </tr>
              ) : (
                filtered.map((tok) => (
                  <tr key={tok.index}>
                    <td className="mono muted">{tok.index}</td>
                    <td>
                      <span className={`token-badge ${getTokenColorClass(tok.type)}`}>
                        {tok.type}
                      </span>
                    </td>
                    <td>
                      <code className="lexeme-pill">{tok.lexeme}</code>
                    </td>
                    <td className="mono">{tok.line}</td>
                    <td className="mono">{tok.column}</td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>
    );
  };

  const renderSemanticTab = () => {
    if (!result) {
      return <div className="empty-stage">Click Compile to run semantic analysis and populate the symbol table.</div>;
    }
    const sem = result.semantic;
    const symbols = result.symbolTable || sem?.symbols || [];
    const warnings = sem?.warnings || [];
    const semErrors = sem?.errors || [];

    return (
      <div className="stage-section">
        <div
          className={`semantic-banner ${
            sem?.status === 'PASSED'
              ? 'banner-success'
              : sem?.status === 'FAILED'
              ? 'banner-error'
              : 'banner-skipped'
          }`}
        >
          {sem?.status === 'PASSED' && <CheckCircle2 size={18} />}
          {sem?.status === 'FAILED' && <XCircle size={18} />}
          {sem?.status !== 'PASSED' && sem?.status !== 'FAILED' && <AlertTriangle size={18} />}
          <div>
            <strong>Semantic Analysis: {sem?.status || 'SKIPPED'}</strong>
            <p>
              {sem?.status === 'PASSED'
                ? 'All declarations, variable references, assignments, and math operations are valid.'
                : sem?.status === 'FAILED'
                ? `Detected ${semErrors.length} semantic error(s). Execution was halted.`
                : 'Skipped because an earlier compiler stage failed.'}
            </p>
          </div>
        </div>

        <h3 className="subsection-title">Symbol Table ({symbols.length})</h3>
        <div className="table-scroll">
          <table className="data-table">
            <thead>
              <tr>
                <th>Variable</th>
                <th>Type</th>
                <th>Current Value</th>
                <th>Declared Line</th>
                <th>Usage</th>
              </tr>
            </thead>
            <tbody>
              {symbols.length === 0 ? (
                <tr>
                  <td colSpan={5} className="table-empty">
                    No variables declared in this program.
                  </td>
                </tr>
              ) : (
                symbols.map((sym) => (
                  <tr key={sym.name}>
                    <td>
                      <code className="var-pill">{sym.name}</code>
                    </td>
                    <td>
                      <span className="token-badge tok-keyword">{sym.type}</span>
                    </td>
                    <td className="mono value-highlight">{sym.value}</td>
                    <td className="mono">{sym.declaredLine}</td>
                    <td>
                      <span className={`usage-pill ${sym.used ? 'usage-yes' : 'usage-no'}`}>
                        {sym.used ? 'Used' : 'Unused'}
                      </span>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>

        {warnings.length > 0 && (
          <div className="warning-box">
            <h4>
              <AlertTriangle size={14} /> Warnings ({warnings.length})
            </h4>
            <ul>
              {warnings.map((w, idx) => (
                <li key={idx}>{w}</li>
              ))}
            </ul>
          </div>
        )}

        {semErrors.length > 0 && (
          <div className="inline-errors">
            <h4>Semantic Errors ({semErrors.length})</h4>
            {semErrors.map((err, idx) => (
              <div key={idx} className="inline-error-card">
                <span className="error-loc">
                  Line {err.line}, Column {err.column}
                </span>
                <span>{err.message}</span>
              </div>
            ))}
          </div>
        )}
      </div>
    );
  };

  const renderTacTab = () => {
    if (!result) {
      return <div className="empty-stage">Click Compile to generate Three-Address Code (TAC) from the AST.</div>;
    }
    const tac = result.tac || [];
    if (tac.length === 0) {
      return (
        <div className="empty-stage">
          No intermediate code generated
          {result.failedStage ? ` (compilation stopped at ${result.failedStage}).` : '.'}
        </div>
      );
    }

    return (
      <div className="stage-section">
        <div className="stage-toolbar">
          <span className="stage-count">
            Generated <strong>{tac.length}</strong> Three-Address Code instructions
          </span>
          <button className="btn btn-xs btn-secondary" onClick={handleCopyTac}>
            {copiedTac ? <Check size={13} /> : <Copy size={13} />}
            {copiedTac ? 'Copied' : 'Copy TAC'}
          </button>
        </div>
        <div className="tac-view">
          {tac.map((line, idx) => (
            <div key={idx} className="tac-line">
              <span className="tac-num">{String(idx + 1).padStart(2, '0')}</span>
              <code className="tac-code">{highlightTacLine(line)}</code>
            </div>
          ))}
        </div>
      </div>
    );
  };

  const renderOutputTab = () => {
    if (!result) {
      return <div className="empty-stage">Click Compile to evaluate the AST and view program output.</div>;
    }

    const outputs = result.output || [];
    const symbols = result.symbolTable || [];

    return (
      <div className="stage-section">
        <div
          className={`semantic-banner ${
            result.success ? 'banner-success' : 'banner-error'
          }`}
        >
          {result.success ? <CheckCircle2 size={18} /> : <XCircle size={18} />}
          <div>
            <strong>
              Execution Status: {result.status}
              {!result.success && result.failedStage ? ` (${result.failedStage} stage)` : ''}
            </strong>
            <p>
              {result.success
                ? `Completed in ${result.durationMs}ms with ${outputs.length} printed value(s).`
                : 'Program was not executed because compilation failed.'}
            </p>
          </div>
        </div>

        <div className="console-panel">
          <div className="console-header">
            <span>Program Output Console</span>
            <span className="mono muted">stdout</span>
          </div>
          <div className="console-body">
            {result.success ? (
              outputs.length > 0 ? (
                outputs.map((val, idx) => (
                  <div key={idx} className="console-line">
                    <span className="console-prompt">&gt;</span>
                    <span className="console-value">{val}</span>
                  </div>
                ))
              ) : (
                <div className="console-empty">
                  Program compiled and executed successfully (no PRINT statements).
                </div>
              )
            ) : (
              <div className="console-error">
                Execution aborted due to {result.failedStage || 'compiler'} error(s).
              </div>
            )}
          </div>
        </div>

        {result.success && symbols.length > 0 && (
          <div className="final-vars">
            <h3 className="subsection-title">Final Variable State</h3>
            <div className="var-chip-grid">
              {symbols.map((sym) => (
                <div key={sym.name} className="var-chip">
                  <span className="var-chip-name">{sym.name}</span>
                  <span className="var-chip-eq">=</span>
                  <span className="var-chip-val">{sym.value}</span>
                </div>
              ))}
            </div>
          </div>
        )}
      </div>
    );
  };

  return (
    <section className="viewer-panel">
      <div className="tabs-header" role="tablist">
        {STAGE_TABS.map((tab) => {
          const Icon = tab.icon;
          const isActive = activeTab === tab.id;
          let count = null;
          if (result && tab.id === 'tokens') count = result.tokens?.length ?? 0;
          if (result && tab.id === 'tac') count = result.tac?.length ?? 0;
          if (result && tab.id === 'output' && result.success) count = result.output?.length ?? 0;

          return (
            <button
              key={tab.id}
              role="tab"
              aria-selected={isActive}
              className={`tab-btn ${isActive ? 'tab-active' : ''}`}
              onClick={() => onSelectTab(tab.id)}
            >
              <Icon size={14} />
              <span>{tab.label}</span>
              {count !== null && <span className="tab-count">{count}</span>}
            </button>
          );
        })}
      </div>

      <div className="tab-content">
        {activeTab === 'source' && renderSourceTab()}
        {activeTab === 'tokens' && renderTokensTab()}
        {activeTab === 'parseTree' && (
          <TreeVisualizer data={result?.parseTree} mode="parseTree" />
        )}
        {activeTab === 'ast' && (
          <TreeVisualizer data={result?.ast} mode="ast" />
        )}
        {activeTab === 'semantic' && renderSemanticTab()}
        {activeTab === 'tac' && renderTacTab()}
        {activeTab === 'output' && renderOutputTab()}
      </div>
    </section>
  );
}
