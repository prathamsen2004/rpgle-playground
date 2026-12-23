import Editor, { type OnMount } from '@monaco-editor/react'
import { useCallback } from 'react'

const starterCode = `**FREE
ctl-opt dftactgrp(*no) actgrp(*new);

dcl-s message varchar(50);

message = 'Hello, RPGLE Playground!';

dsply message;

`

interface RpgEditorProps {
  onChange: (value: string) => void
}

function RpgEditor({ onChange }: RpgEditorProps) {
  const handleMount: OnMount = useCallback((editor, monaco) => {
    monaco.editor.defineTheme('rpgle-dark', {
      base: 'vs-dark',
      inherit: true,
      rules: [
        { token: 'keyword', foreground: '20D6C2', fontStyle: 'bold' },
        { token: 'string', foreground: 'E6B673' },
        { token: 'comment', foreground: '71839B', fontStyle: 'italic' },
      ],
      colors: {
        'editor.background': '#0D1525',
        'editor.foreground': '#E6EDF7',
        'editorLineNumber.foreground': '#66758B',
        'editorLineNumber.activeForeground': '#20D6C2',
        'editorCursor.foreground': '#20D6C2',
        'editor.selectionBackground': '#204B55',
        'editor.lineHighlightBackground': '#142033',
      },
    })

    monaco.editor.setTheme('rpgle-dark')
    editor.focus()
  }, [])

  return (
    <div style={{ width: '100%', height: '100%' }}>
      <Editor
        height="100%"
        defaultLanguage="rpg"
        defaultValue={starterCode}
        theme="rpgle-dark"
        onChange={(value) => onChange(value ?? '')}
        onMount={handleMount}
        options={{
          automaticLayout: true,
          fontFamily: '"JetBrains Mono", Consolas, monospace',
          fontSize: 13,
          lineHeight: 22,
          minimap: { enabled: false },
          scrollBeyondLastLine: false,
          tabSize: 4,
          insertSpaces: true,
          wordWrap: 'off',
          padding: { top: 14, bottom: 14 },
          renderLineHighlight: 'line',
          smoothScrolling: true,
          cursorBlinking: 'smooth',
          folding: true,
          lineNumbers: 'on',
        }}
      />
    </div>
  )
}

export default RpgEditor
