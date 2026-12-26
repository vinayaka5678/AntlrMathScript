import React, { useEffect, useMemo, useState, useCallback } from 'react';
import { CheckCircle2, XCircle } from 'lucide-react';
import Header from './components/Header.jsx';
import PipelineBar from './components/PipelineBar.jsx';
import CodeEditor from './components/CodeEditor.jsx';
import StageTabs from './components/StageTabs.jsx';
import ErrorPanel from './components/ErrorPanel.jsx';
import { SAMPLE_PROGRAMS } from './data/samples.js';
import { compileSource, checkBackendHealth } from './api/compilerApi.js';

export default function App() {
  const [selectedSampleId, setSelectedSampleId] = useState(SAMPLE_PROGRAMS[0].id);
  const [sourceCode, setSourceCode] = useState(SAMPLE_PROGRAMS[0].code);
  const [compileResult, setCompileResult] = useState(null);
  const [compiling, setCompiling] = useState(false);
  const [activeTab, setActiveTab] = useState('output');
  const [backendStatus, setBackendStatus] = useState({ online: false });
  const [toast, setToast] = useState(null);

  const showToast = useCallback((type, message) => {
    setToast({ type, message });
  }, []);

  useEffect(() => {
    if (!toast) return;
    const timer = setTimeout(() => setToast(null), 3500);
    return () => clearTimeout(timer);
  }, [toast]);

  // Poll backend health on mount and periodically
  useEffect(() => {
    let active = true;
    const poll = async () => {
      const status = await checkBackendHealth();
      if (active) setBackendStatus(status);
    };
    poll();
    const interval = setInterval(poll, 10000);
    return () => {
      active = false;
      clearInterval(interval);
    };
  }, []);

  const handleCompile = useCallback(async () => {
    setCompiling(true);
    try {
      const data = await compileSource(sourceCode);
      setCompileResult(data);
      setBackendStatus((prev) => ({ ...prev, online: true }));

      if (data.success) {
        const printed = data.output?.length
          ? `Output: ${data.output.join(', ')}`
          : 'Program compiled cleanly.';
        showToast('success', `Compilation succeeded (${data.durationMs}ms). ${printed}`);
      } else {
        showToast(
          'error',
          `Compilation failed at ${data.failedStage || 'UNKNOWN'} stage.`
        );
        if (data.failedStage === 'LEXICAL') setActiveTab('tokens');
        else if (data.failedStage === 'SYNTAX') setActiveTab('parseTree');
        else if (data.failedStage === 'SEMANTIC') setActiveTab('semantic');
      }
    } catch (err) {
      const networkError = {
        success: false,
        status: 'FAILED',
        failedStage: 'NETWORK',
        sourceCode,
        tokens: [],
        parseTree: null,
        ast: null,
        semantic: { success: false, status: 'SKIPPED', symbols: [], errors: [], warnings: [] },
        symbolTable: [],
        tac: [],
        output: [],
        errors: [
          {
            category: 'NETWORK',
            message: err.message,
            line: 0,
            column: 0
          }
        ],
        durationMs: 0
      };
      setCompileResult(networkError);
      setBackendStatus({ online: false });
      showToast('error', 'Backend server unreachable at http://localhost:9080.');
    } finally {
      setCompiling(false);
    }
  }, [sourceCode, showToast]);

  const handleSelectSample = (sampleId) => {
    const sample = SAMPLE_PROGRAMS.find((s) => s.id === sampleId);
    if (!sample) return;
    setSelectedSampleId(sampleId);
    setSourceCode(sample.code);
    setCompileResult(null);
  };

  const handleClear = () => {
    setSourceCode('');
    setCompileResult(null);
  };

  const errorLines = useMemo(() => {
    const set = new Set();
    if (compileResult?.errors) {
      compileResult.errors.forEach((e) => {
        if (e.line > 0) set.add(e.line);
      });
    }
    return set;
  }, [compileResult]);

  return (
    <div className="app-shell">
      <Header
        backendStatus={backendStatus}
        compileResult={compileResult}
        compiling={compiling}
        onCompile={handleCompile}
      />

      <PipelineBar
        result={compileResult}
        activeTab={activeTab}
        onSelectTab={setActiveTab}
      />

      <main className="workspace">
        <CodeEditor
          sourceCode={sourceCode}
          onChange={setSourceCode}
          onCompile={handleCompile}
          onClear={handleClear}
          compiling={compiling}
          errorLines={errorLines}
          selectedSampleId={selectedSampleId}
          onSelectSample={handleSelectSample}
        />

        <div className="main-column">
          <StageTabs
            activeTab={activeTab}
            onSelectTab={setActiveTab}
            sourceCode={sourceCode}
            result={compileResult}
          />
          <ErrorPanel
            errors={compileResult?.errors}
            failedStage={compileResult?.failedStage}
            onJumpToStage={setActiveTab}
          />
        </div>
      </main>

      {toast && (
        <div className={`toast toast-${toast.type}`} role="status">
          {toast.type === 'success' ? (
            <CheckCircle2 size={16} />
          ) : (
            <XCircle size={16} />
          )}
          <span>{toast.message}</span>
        </div>
      )}
    </div>
  );
}
