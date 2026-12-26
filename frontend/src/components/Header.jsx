import React from 'react';
import {
  Cpu,
  Play,
  Loader2,
  CheckCircle2,
  XCircle,
  Circle,
  Wifi,
  WifiOff
} from 'lucide-react';

export default function Header({
  backendStatus,
  compileResult,
  compiling,
  onCompile
}) {
  const renderCompileBadge = () => {
    if (compiling) {
      return (
        <span className="status-pill status-running">
          <Loader2 size={14} className="spin" />
          Compiling...
        </span>
      );
    }
    if (!compileResult) {
      return (
        <span className="status-pill status-idle">
          <Circle size={12} />
          Ready
        </span>
      );
    }
    if (compileResult.success) {
      return (
        <span className="status-pill status-success">
          <CheckCircle2 size={14} />
          SUCCESS ({compileResult.durationMs}ms)
        </span>
      );
    }
    return (
      <span className="status-pill status-error">
        <XCircle size={14} />
        FAILED · {compileResult.failedStage || 'ERROR'}
      </span>
    );
  };

  return (
    <header className="app-header">
      <div className="header-left">
        <div className="brand-mark">
          <Cpu size={22} />
        </div>
        <div className="brand-text">
          <div className="brand-title-row">
            <h1>MathCompiler</h1>
            <span className="badge badge-lang">MathScript</span>
            <span className="badge badge-antlr">ANTLR 4.13.2</span>
          </div>
          <p className="brand-subtitle">
            Mathematical Expression Compiler &amp; Pipeline Visualizer
          </p>
        </div>
      </div>

      <div className="header-right">
        <span
          className={`status-pill ${
            backendStatus.online ? 'status-backend-on' : 'status-backend-off'
          }`}
          title={
            backendStatus.online
              ? 'Connected to Spring Boot backend at http://localhost:9080'
              : 'Spring Boot backend is unreachable at http://localhost:9080'
          }
        >
          {backendStatus.online ? <Wifi size={14} /> : <WifiOff size={14} />}
          {backendStatus.online ? 'Backend Online' : 'Backend Offline'}
        </span>

        {renderCompileBadge()}

        <button
          className="btn btn-primary"
          onClick={onCompile}
          disabled={compiling}
          title="Compile MathScript code (Ctrl + Enter)"
        >
          {compiling ? (
            <>
              <Loader2 size={15} className="spin" />
              Compiling
            </>
          ) : (
            <>
              <Play size={15} />
              Compile
            </>
          )}
        </button>
      </div>
    </header>
  );
}
