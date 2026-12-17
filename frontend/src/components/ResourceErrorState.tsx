import React from 'react';
import { Link } from 'react-router-dom';
import { AlertCircle, ArrowLeft, RotateCcw } from 'lucide-react';

interface ResourceErrorStateProps {
  isNotFound: boolean;
  notFoundTitle: string;
  notFoundDescription: string;
  errorMessage?: string;
  backTo: string;
  backLabel: string;
  onRetry?: () => void;
}

export const ResourceErrorState: React.FC<ResourceErrorStateProps> = ({
  isNotFound,
  notFoundTitle,
  notFoundDescription,
  errorMessage,
  backTo,
  backLabel,
  onRetry,
}) => {
  return (
    <div className="py-16 flex items-center justify-center">
      <div className="bg-zinc-900 border border-zinc-800 rounded-lg p-8 max-w-md w-full text-center space-y-4 shadow-sm">
        <AlertCircle
          className={`w-8 h-8 mx-auto ${isNotFound ? 'text-zinc-400' : 'text-red-500'}`}
        />

        {isNotFound ? (
          <div className="space-y-1.5">
            <p className="text-[11px] font-mono uppercase tracking-widest text-zinc-500">
              404 NOT_FOUND
            </p>
            <h2 className="text-base font-bold text-zinc-100">{notFoundTitle}</h2>
            <p className="text-xs text-zinc-400 leading-relaxed">{notFoundDescription}</p>
          </div>
        ) : (
          <div className="space-y-1.5">
            <h2 className="text-sm font-semibold text-red-400">
              데이터를 불러오는 중 오류가 발생했습니다.
            </h2>
            {errorMessage && (
              <p className="text-xs text-zinc-400 font-mono whitespace-pre-wrap">
                {errorMessage}
              </p>
            )}
          </div>
        )}

        <div className="flex flex-wrap items-center justify-center gap-3 pt-2">
          {!isNotFound && onRetry && (
            <button
              type="button"
              onClick={onRetry}
              className="inline-flex items-center gap-1.5 px-4 py-1.5 bg-zinc-800 hover:bg-zinc-700 text-zinc-200 text-xs font-medium rounded border border-zinc-700 transition-colors cursor-pointer"
            >
              <RotateCcw className="w-3.5 h-3.5" />
              <span>다시 시도</span>
            </button>
          )}
          <Link
            to={backTo}
            className="inline-flex items-center gap-1.5 px-4 py-1.5 bg-indigo-600/90 hover:bg-indigo-500 text-white text-xs font-medium rounded transition-colors"
          >
            <ArrowLeft className="w-3.5 h-3.5" />
            <span>{backLabel}</span>
          </Link>
        </div>
      </div>
    </div>
  );
};
