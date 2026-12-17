import React from 'react';
import { Link } from 'react-router-dom';
import { ArrowLeft, FileQuestion } from 'lucide-react';

export const NotFoundPage: React.FC = () => {
  return (
    <div className="py-16 flex items-center justify-center">
      <div className="bg-zinc-900 border border-zinc-800 rounded-lg p-8 md:p-10 max-w-md w-full text-center space-y-5 shadow-sm">
        <div className="w-12 h-12 rounded-full bg-zinc-950 border border-zinc-800 flex items-center justify-center mx-auto">
          <FileQuestion className="w-6 h-6 text-indigo-400" />
        </div>

        <div className="space-y-2">
          <p className="text-xs font-mono uppercase tracking-widest text-indigo-400">
            404 NOT_FOUND
          </p>
          <h2 className="text-xl font-bold tracking-tight text-zinc-100">
            페이지를 찾을 수 없습니다
          </h2>
          <p className="text-xs text-zinc-400 leading-relaxed">
            요청하신 경로가 존재하지 않거나 이동되었습니다. 주소를 다시 확인해 주세요.
          </p>
        </div>

        <div className="pt-2">
          <Link
            to="/questions"
            className="inline-flex items-center justify-center gap-2 px-4 py-2 bg-indigo-600 hover:bg-indigo-500 active:bg-indigo-700 text-white rounded text-xs font-medium transition-colors shadow-sm"
          >
            <ArrowLeft className="w-3.5 h-3.5" />
            <span>면접 질문 목록으로</span>
          </Link>
        </div>
      </div>
    </div>
  );
};
