import React from 'react';
import { Link } from 'react-router-dom';
import { ArrowLeft, Lock, RotateCcw } from 'lucide-react';

interface WritePolicyNoticeProps {
  title: string;
  description: string;
  backTo: string;
  backLabel: string;
  isError?: boolean;
  onRetry?: () => void;
}

export const WritePolicyNotice: React.FC<WritePolicyNoticeProps> = ({
  title,
  description,
  backTo,
  backLabel,
  isError = false,
  onRetry,
}) => {
  return (
    <div className="py-16 flex items-center justify-center">
      <div className="bg-zinc-900 border border-zinc-800 rounded-lg p-8 max-w-md w-full text-center space-y-4 shadow-sm">
        <Lock className={`w-8 h-8 mx-auto ${isError ? 'text-red-500' : 'text-zinc-400'}`} />
        <div className="space-y-1.5">
          <h2 className={`text-base font-bold ${isError ? 'text-red-400' : 'text-zinc-100'}`}>
            {title}
          </h2>
          <p className="text-xs text-zinc-400 leading-relaxed">{description}</p>
        </div>

        <div className="flex flex-wrap items-center justify-center gap-3 pt-2">
          {isError && onRetry && (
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
