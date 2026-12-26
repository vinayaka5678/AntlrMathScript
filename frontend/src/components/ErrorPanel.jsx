import React from 'react';
import { AlertTriangle, XCircle } from 'lucide-react';

export default function ErrorPanel({ errors, failedStage, onJumpToStage }) {
  if (!errors || errors.length === 0) {
    return null;
  }

  const stageTabMap = {
    LEXICAL: 'tokens',
    SYNTAX: 'parseTree',
    SEMANTIC: 'semantic',
    EVALUATION: 'output',
    RUNTIME: 'output',
    NETWORK: 'output'
  };

  return (
    <section className="error-panel" role="alert">
      <div className="error-panel-header">
        <div className="error-panel-title">
          <XCircle size={17} />
          <span>
            Compilation Failed
            {failedStage ? ` at Stage: ${failedStage}` : ''}
          </span>
          <span className="error-count-badge">
            {errors.length} {errors.length === 1 ? 'error' : 'errors'}
          </span>
        </div>
        {failedStage && stageTabMap[failedStage] && (
          <button
            className="btn btn-xs btn-secondary"
            onClick={() => onJumpToStage(stageTabMap[failedStage])}
          >
            Inspect Stage
          </button>
        )}
      </div>

      <div className="error-list">
        {errors.map((err, index) => (
          <div key={index} className="error-item">
            <AlertTriangle size={15} className="error-item-icon" />
            <div className="error-item-body">
              <div className="error-item-meta">
                <span className={`error-cat error-cat-${(err.category || 'ERROR').toLowerCase()}`}>
                  {err.category || 'ERROR'}
                </span>
                {err.line > 0 && (
                  <span className="error-loc">
                    Line {err.line}, Column {err.column}
                  </span>
                )}
              </div>
              <p className="error-message">{err.message}</p>
            </div>
          </div>
        ))}
      </div>
    </section>
  );
}
