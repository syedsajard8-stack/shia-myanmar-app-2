import React, { useMemo, useState } from 'react';
import { Check, Copy, FileCode2, FolderTree, Search } from 'lucide-react';

const androidFilesRaw = import.meta.glob('/android/**/*.{kt,kts,xml,toml,pro}', {
  query: '?raw',
  import: 'default',
  eager: true,
}) as Record<string, string>;

const androidGradlePropsRaw = import.meta.glob('/android/**/*.properties', {
  query: '?raw',
  import: 'default',
  eager: true,
}) as Record<string, string>;

export const AndroidSourceExplorer: React.FC = () => {
  const allFiles = useMemo(() => {
    const merged: Record<string, string> = {
      ...androidGradlePropsRaw,
      ...androidFilesRaw,
    };
    return Object.entries(merged)
      .map(([path, content]) => ({
        path: path.replace(/^\//, ''),
        content,
      }))
      .sort((a, b) => a.path.localeCompare(b.path));
  }, []);

  const [searchQuery, setSearchQuery] = useState('');
  const [selectedPath, setSelectedPath] = useState<string>(
    () =>
      allFiles.find((f) => f.path.endsWith('HomeScreen.kt'))?.path ??
      allFiles[0]?.path ??
      ''
  );
  const [copied, setCopied] = useState(false);

  const filteredFiles = useMemo(() => {
    const q = searchQuery.trim().toLowerCase();
    if (!q) return allFiles;
    return allFiles.filter((f) => f.path.toLowerCase().includes(q));
  }, [allFiles, searchQuery]);

  const activeFile = useMemo(
    () => allFiles.find((f) => f.path === selectedPath) ?? filteredFiles[0] ?? null,
    [allFiles, filteredFiles, selectedPath]
  );

  const handleCopy = async () => {
    if (!activeFile) return;
    try {
      await navigator.clipboard.writeText(activeFile.content);
      setCopied(true);
      setTimeout(() => setCopied(false), 1800);
    } catch {
      // Clipboard API unavailable in restricted context
    }
  };

  return (
    <div className="rounded-2xl border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900 overflow-hidden">
      {/* Header & Search */}
      <div className="p-4 border-b border-slate-200 dark:border-slate-800 flex flex-col sm:flex-row sm:items-center justify-between gap-3">
        <div className="flex items-center gap-2.5">
          <FolderTree className="w-5 h-5 text-emerald-600 shrink-0" />
          <div>
            <h3 className="text-base font-semibold text-slate-900 dark:text-slate-100">
              Native Android Project Source
            </h3>
            <p className="text-xs text-slate-500 dark:text-slate-400 font-mono-tabular">
              {allFiles.length} files · Kotlin · Jetpack Compose · Material 3
            </p>
          </div>
        </div>

        <div className="relative w-full sm:w-64">
          <Search className="w-4 h-4 text-slate-400 absolute left-3 top-1/2 -translate-y-1/2 pointer-events-none" />
          <input
            type="text"
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            placeholder="Filter Kotlin or XML files..."
            aria-label="Filter Android source files"
            className="w-full h-10 pl-9 pr-3 text-sm rounded-xl border border-slate-200 dark:border-slate-700 bg-slate-50 dark:bg-slate-950 text-slate-900 dark:text-slate-100 placeholder:text-slate-400 focus:outline-none focus:ring-2 focus:ring-emerald-600/40"
          />
        </div>
      </div>

      {/* Split Explorer */}
      <div className="grid grid-cols-1 lg:grid-cols-12 min-h-[540px]">
        {/* File List */}
        <div className="lg:col-span-5 border-b lg:border-b-0 lg:border-r border-slate-200 dark:border-slate-800 max-h-[260px] lg:max-h-[580px] overflow-y-auto divide-y divide-slate-100 dark:divide-slate-800/70">
          {filteredFiles.length === 0 ? (
            <div className="p-6 text-sm text-slate-500 text-center">
              No matching Android project files.
            </div>
          ) : (
            filteredFiles.map((file) => {
              const isSelected = activeFile?.path === file.path;
              const shortName = file.path.split('/').pop() ?? file.path;
              const dirPath = file.path
                .replace('android/app/src/main/java/org/shiamyanmar/companion/', '')
                .replace(`/${shortName}`, '');

              return (
                <button
                  key={file.path}
                  type="button"
                  onClick={() => setSelectedPath(file.path)}
                  className={`w-full min-h-[48px] px-4 py-2.5 text-left flex items-start gap-2.5 transition-colors ${
                    isSelected
                      ? 'bg-emerald-50/80 dark:bg-emerald-950/40 text-emerald-800 dark:text-emerald-300'
                      : 'hover:bg-slate-50 dark:hover:bg-slate-800/50 text-slate-700 dark:text-slate-300'
                  }`}
                >
                  <FileCode2 className="w-4 h-4 shrink-0 mt-0.5 text-emerald-600" />
                  <div className="min-w-0">
                    <div className="text-sm font-medium truncate">{shortName}</div>
                    <div className="text-[11px] text-slate-500 dark:text-slate-400 truncate font-mono-tabular">
                      {dirPath === shortName ? 'android root' : dirPath}
                    </div>
                  </div>
                </button>
              );
            })
          )}
        </div>

        {/* Source Code Pane */}
        <div className="lg:col-span-7 flex flex-col bg-slate-950 text-slate-100 max-h-[580px]">
          {activeFile ? (
            <>
              <div className="px-4 py-2.5 bg-slate-900 border-b border-slate-800 flex items-center justify-between gap-3 shrink-0">
                <span className="text-xs font-mono-tabular text-slate-300 truncate">
                  {activeFile.path}
                </span>
                <button
                  type="button"
                  onClick={handleCopy}
                  className="min-h-[36px] px-3 py-1.5 rounded-lg bg-slate-800 hover:bg-slate-700 text-xs font-medium text-slate-100 inline-flex items-center gap-1.5 shrink-0 transition-colors"
                >
                  {copied ? (
                    <>
                      <Check className="w-3.5 h-3.5 text-emerald-400" />
                      <span>Copied</span>
                    </>
                  ) : (
                    <>
                      <Copy className="w-3.5 h-3.5 text-slate-300" />
                      <span>Copy</span>
                    </>
                  )}
                </button>
              </div>
              <pre className="p-4 text-xs leading-relaxed font-mono-tabular overflow-auto flex-1 text-slate-200">
                <code>{activeFile.content}</code>
              </pre>
            </>
          ) : (
            <div className="p-6 text-sm text-slate-400">Select a file to inspect its Kotlin source.</div>
          )}
        </div>
      </div>
    </div>
  );
};
