import React from 'react';
import { ChevronRight, Check, X, Minus } from 'lucide-react';

const STAGES = [
  { id: 'source', label: 'Source', match: ['INPUT'] },
  { id: 'tokens', label: 'Lexer', match: ['LEXICAL'] },
  { id: 'parseTree', label: 'Parser & Tree', match: ['SYNTAX'] },
  { id: 'ast', label: 'AST', match: [] },
  { id: 'semantic', label: 'Semantic', match: ['SEMANTIC'] },
  { id: 'tac', label: 'TAC Code', match: [] },
  { id: 'output', label: 'Output', match: ['EVALUATION', 'RUNTIME'] }
];

const STAGE_ORDER = ['INPUT', 'LEXICAL', 'SYNTAX', 'SEMANTIC', 'EVALUATION', 'RUNTIME', 'INTERNAL'];

export default function PipelineBar({ result, activeTab, onSelectTab }) {
  const getStageState = (stage) => {
    if (!result) return 'pending';
    if (result.success) return 'passed';

    const failedStage = result.failedStage;
    if (stage.match.includes(failedStage)) return 'failed';

    // Determine whether this stage ran before the failure
    const failedIdx = STAGE_ORDER.indexOf(failedStage);
    const stageFailedMap = {
      source: 'INPUT',
      tokens: 'LEXICAL',
      parseTree: 'SYNTAX',
      ast: 'SYNTAX',
      semantic: 'SEMANTIC',
      tac: 'EVALUATION',
      output: 'EVALUATION'
    };
    const thisStageOrder = STAGE_ORDER.indexOf(stageFailedMap[stage.id]);
    if (failedStage === 'SYNTAX' && stage.id === 'ast') return 'skipped';
    if (failedStage === 'LEXICAL' && stage.id === 'tokens') return 'failed';
    if (thisStageOrder < failedIdx) return 'passed';
    if (stage.id === 'tokens' && result.tokens && result.tokens.length > 0 && failedStage !== 'LEXICAL') {
      return 'passed';
    }
    if (stage.id === 'parseTree' && result.parseTree && failedStage !== 'SYNTAX') {
      return 'passed';
    }
    if (stage.id === 'ast' && result.ast) return 'passed';
    return 'skipped';
  };

  return (
    <nav className="pipeline-bar" aria-label="Compiler pipeline stages">
      {STAGES.map((stage, idx) => {
        const state = getStageState(stage);
        const isActive = activeTab === stage.id;
        return (
          <React.Fragment key={stage.id}>
            <button
              className={`pipeline-step pipeline-${state} ${isActive ? 'pipeline-active' : ''}`}
              onClick={() => onSelectTab(stage.id)}
            >
              <span className="pipeline-icon">
                {state === 'passed' && <Check size={12} />}
                {state === 'failed' && <X size={12} />}
                {(state === 'pending' || state === 'skipped') && <Minus size={11} />}
              </span>
              <span className="pipeline-label">{stage.label}</span>
            </button>
            {idx < STAGES.length - 1 && (
              <ChevronRight size={14} className="pipeline-arrow" />
            )}
          </React.Fragment>
        );
      })}
    </nav>
  );
}
