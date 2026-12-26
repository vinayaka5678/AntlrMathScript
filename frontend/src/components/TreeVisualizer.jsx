import React, { useState, useMemo } from 'react';
import { ChevronRight, ChevronDown, Maximize2, Minimize2 } from 'lucide-react';

function getAstBadgeClass(nodeType) {
  switch (nodeType) {
    case 'ProgramNode':
      return 'tree-badge-program';
    case 'DeclarationNode':
      return 'tree-badge-decl';
    case 'AssignmentNode':
      return 'tree-badge-assign';
    case 'PrintNode':
      return 'tree-badge-print';
    case 'BinaryExpressionNode':
      return 'tree-badge-binary';
    case 'UnaryExpressionNode':
      return 'tree-badge-unary';
    case 'VariableNode':
      return 'tree-badge-var';
    case 'NumberNode':
      return 'tree-badge-num';
    default:
      return 'tree-badge-rule';
  }
}

function collectAllPaths(node, path = '0', result = new Set()) {
  if (!node) return result;
  const children = node.children || [];
  if (children.length > 0) {
    result.add(path);
    children.forEach((child, idx) => collectAllPaths(child, `${path}-${idx}`, result));
  }
  return result;
}

function countNodes(node) {
  if (!node) return 0;
  const children = node.children || [];
  return 1 + children.reduce((sum, c) => sum + countNodes(c), 0);
}

function TreeNodeItem({ node, path, mode, expandedSet, togglePath }) {
  const children = node.children || [];
  const hasChildren = children.length > 0;
  const isExpanded = expandedSet.has(path);

  const isParseTree = mode === 'parseTree';
  const isToken = isParseTree && node.nodeType === 'TOKEN';
  const isErrorToken = isToken && node.name === 'ERROR';

  return (
    <div className="tree-node-wrapper">
      <div
        className={`tree-node-row ${hasChildren ? 'tree-node-clickable' : ''}`}
        onClick={() => hasChildren && togglePath(path)}
      >
        <span className="tree-toggle-icon">
          {hasChildren ? (
            isExpanded ? <ChevronDown size={14} /> : <ChevronRight size={14} />
          ) : (
            <span className="tree-leaf-dot" />
          )}
        </span>

        {isParseTree ? (
          <div className="tree-node-content">
            <span
              className={`tree-badge ${
                isErrorToken
                  ? 'tree-badge-error'
                  : isToken
                  ? 'tree-badge-token'
                  : 'tree-badge-rule'
              }`}
            >
              {isToken ? 'TOKEN' : 'RULE'}
            </span>
            <span className={`tree-node-name ${isToken ? 'tree-token-name' : 'tree-rule-name'}`}>
              {node.name}
            </span>
            {isToken && node.text !== null && (
              <code className="tree-token-text">{node.text}</code>
            )}
            {node.line > 0 && (
              <span className="tree-loc">
                L{node.line}:C{node.column}
              </span>
            )}
          </div>
        ) : (
          <div className="tree-node-content">
            <span className={`tree-badge ${getAstBadgeClass(node.nodeType)}`}>
              {node.nodeType.replace('Node', '')}
            </span>
            <span className="tree-ast-label">{node.label}</span>
            {node.nodeType === 'BinaryExpressionNode' && (
              <span className="tree-ast-detail">operator: {node.operator}</span>
            )}
            {node.nodeType === 'NumberNode' && node.raw && node.raw !== node.label && (
              <span className="tree-ast-detail">raw: {node.raw}</span>
            )}
            {node.line > 0 && (
              <span className="tree-loc">
                L{node.line}:C{node.column}
              </span>
            )}
          </div>
        )}
      </div>

      {hasChildren && isExpanded && (
        <div className="tree-children">
          {children.map((child, idx) => (
            <TreeNodeItem
              key={`${path}-${idx}`}
              node={child}
              path={`${path}-${idx}`}
              mode={mode}
              expandedSet={expandedSet}
              togglePath={togglePath}
            />
          ))}
        </div>
      )}
    </div>
  );
}

export default function TreeVisualizer({ data, mode }) {
  const allPaths = useMemo(() => collectAllPaths(data), [data]);
  const totalNodes = useMemo(() => countNodes(data), [data]);
  const [expandedSet, setExpandedSet] = useState(() => collectAllPaths(data));

  // Keep expanded state synced when a new tree arrives
  React.useEffect(() => {
    setExpandedSet(collectAllPaths(data));
  }, [data]);

  const togglePath = (path) => {
    setExpandedSet((prev) => {
      const next = new Set(prev);
      if (next.has(path)) {
        next.delete(path);
      } else {
        next.add(path);
      }
      return next;
    });
  };

  if (!data) {
    return (
      <div className="empty-stage">
        No {mode === 'parseTree' ? 'parse tree' : 'AST'} generated yet.
      </div>
    );
  }

  return (
    <div className="tree-panel">
      <div className="tree-toolbar">
        <div className="tree-stats">
          <span>
            <strong>{totalNodes}</strong> nodes
          </span>
          {mode === 'parseTree' ? (
            <span className="tree-legend">
              <span className="legend-dot legend-rule" /> Grammar Rule
              <span className="legend-dot legend-token" /> Terminal Token
            </span>
          ) : (
            <span className="tree-legend">
              <span className="legend-dot legend-stmt" /> Statement
              <span className="legend-dot legend-op" /> Operator
              <span className="legend-dot legend-leaf" /> Literal / Variable
            </span>
          )}
        </div>
        <div className="tree-actions">
          <button
            className="btn btn-xs btn-secondary"
            onClick={() => setExpandedSet(new Set(allPaths))}
          >
            <Maximize2 size={12} /> Expand All
          </button>
          <button
            className="btn btn-xs btn-secondary"
            onClick={() => setExpandedSet(new Set(['0']))}
          >
            <Minimize2 size={12} /> Collapse All
          </button>
        </div>
      </div>
      <div className="tree-scroll">
        <TreeNodeItem
          node={data}
          path="0"
          mode={mode}
          expandedSet={expandedSet}
          togglePath={togglePath}
        />
      </div>
    </div>
  );
}
