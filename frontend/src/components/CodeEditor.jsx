import React, { useRef, useState } from 'react';
import {
  Play,
  Trash2,
  BookOpen,
  ChevronDown,
  ChevronUp,
  Code2,
  Loader2
} from 'lucide-react';
import { SAMPLE_PROGRAMS, SYNTAX_REFERENCE } from '../data/samples.js';

export default function CodeEditor({
  sourceCode,
  onChange,
  onCompile,
  onClear,
  compiling,
  errorLines,
  selectedSampleId,
  onSelectSample
}) {
  const [showRef, setShowRef] = useState(true);
  const gutterRef = useRef(null);
  const textareaRef = useRef(null);

  const lines = sourceCode.split('\n');
  const lineCount = Math.max(lines.length, 1);

  const syncScroll = () => {
    if (gutterRef.current && textareaRef.current) {
      gutterRef.current.scrollTop = textareaRef.current.scrollTop;
    }
  };

  const handleKeyDown = (e) => {
    if ((e.ctrlKey || e.metaKey) && e.key === 'Enter') {
      e.preventDefault();
      onCompile();
      return;
    }
    if (e.key === 'Tab') {
      e.preventDefault();
      const start = e.target.selectionStart;
      const end = e.target.selectionEnd;
      const updated = sourceCode.slice(0, start) + '  ' + sourceCode.slice(end);
      onChange(updated);
      requestAnimationFrame(() => {
        if (textareaRef.current) {
          textareaRef.current.selectionStart = textareaRef.current.selectionEnd = start + 2;
        }
      });
    }
  };

  const selectedSample = SAMPLE_PROGRAMS.find((s) => s.id === selectedSampleId);

  return (
    <aside className="editor-panel">
      <div className="panel-header">
        <div className="panel-title">
          <Code2 size={16} />
          <span>MathScript Editor</span>
        </div>
        <span className="shortcut-hint">Ctrl + Enter</span>
      </div>

      <div className="sample-bar">
        <label htmlFor="sample-select" className="sample-label">
          Sample Program
        </label>
        <select
          id="sample-select"
          className="sample-select"
          value={selectedSampleId}
          onChange={(e) => onSelectSample(e.target.value)}
        >
          {SAMPLE_PROGRAMS.map((sample) => (
            <option key={sample.id} value={sample.id}>
              {sample.label}
            </option>
          ))}
        </select>
        {selectedSample && (
          <div className="sample-meta">
            <span>{selectedSample.description}</span>
            <span className="sample-expected">Expected: {selectedSample.expected}</span>
          </div>
        )}
      </div>

      <div className="editor-container">
        <div className="editor-gutter" ref={gutterRef} aria-hidden="true">
          {Array.from({ length: lineCount }, (_, i) => {
            const lineNum = i + 1;
            const hasError = errorLines.has(lineNum);
            return (
              <div
                key={lineNum}
                className={`gutter-line ${hasError ? 'gutter-error' : ''}`}
              >
                {lineNum}
              </div>
            );
          })}
        </div>
        <textarea
          ref={textareaRef}
          className="editor-textarea"
          value={sourceCode}
          onChange={(e) => onChange(e.target.value)}
          onScroll={syncScroll}
          onKeyDown={handleKeyDown}
          spellCheck={false}
          placeholder={`LET a = 10 + 20 * (5 - 2);\nLET b = a ^ 2;\nPRINT b;`}
          aria-label="MathScript source code editor"
        />
      </div>

      <div className="editor-actions">
        <button
          className="btn btn-primary btn-grow"
          onClick={onCompile}
          disabled={compiling}
        >
          {compiling ? (
            <>
              <Loader2 size={15} className="spin" />
              Compiling...
            </>
          ) : (
            <>
              <Play size={15} />
              Compile &amp; Run
            </>
          )}
        </button>
        <button
          className="btn btn-secondary"
          onClick={onClear}
          disabled={compiling}
          title="Clear source code"
        >
          <Trash2 size={15} />
          Clear
        </button>
      </div>

      <div className="reference-card">
        <button
          className="reference-toggle"
          onClick={() => setShowRef((v) => !v)}
        >
          <span className="reference-title">
            <BookOpen size={14} />
            MathScript Syntax Reference
          </span>
          {showRef ? <ChevronUp size={15} /> : <ChevronDown size={15} />}
        </button>
        {showRef && (
          <div className="reference-body">
            {SYNTAX_REFERENCE.map((item) => (
              <div key={item.construct} className="ref-row">
                <span className="ref-construct">{item.construct}</span>
                <code className="ref-syntax">{item.syntax}</code>
              </div>
            ))}
          </div>
        )}
      </div>
    </aside>
  );
}
