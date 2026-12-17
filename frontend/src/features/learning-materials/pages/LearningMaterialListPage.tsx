import React, { useCallback, useEffect, useRef, useState } from 'react';
import { Link } from 'react-router-dom';
import { Plus, AlertCircle } from 'lucide-react';
import { getLearningMaterials } from '../api/learningMaterialApi';
import type { LearningMaterial } from '../types/learningMaterial';
import { LearningMaterialTable } from '../components/LearningMaterialTable';

export const LearningMaterialListPage: React.FC = () => {
  const [materials, setMaterials] = useState<LearningMaterial[]>([]);
  const [isLoading, setIsLoading] = useState<boolean>(true);
  const [error, setError] = useState<Error | null>(null);

  const abortControllerRef = useRef<AbortController | null>(null);
  const latestRequestIdRef = useRef<number>(0);

  const fetchMaterials = useCallback(async () => {
    abortControllerRef.current?.abort();
    const controller = new AbortController();
    abortControllerRef.current = controller;

    const requestId = ++latestRequestIdRef.current;
    setIsLoading(true);
    setError(null);

    try {
      const data = await getLearningMaterials(controller.signal);
      if (requestId !== latestRequestIdRef.current) {
        return;
      }
      setMaterials(data);
    } catch (err) {
      if (controller.signal.aborted || (err instanceof DOMException && err.name === 'AbortError')) {
        return;
      }
      if (requestId !== latestRequestIdRef.current) {
        return;
      }
      setError(err instanceof Error ? err : new Error('학습 자료 목록을 불러오는 중 오류가 발생했습니다.'));
    } finally {
      if (requestId === latestRequestIdRef.current) {
        setIsLoading(false);
      }
    }
  }, []);

  useEffect(() => {
    void fetchMaterials();
    return () => {
      abortControllerRef.current?.abort();
    };
  }, [fetchMaterials]);

  return (
    <div className="space-y-6">
      {/* Top Section */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <h2 className="text-xl font-bold tracking-tight text-zinc-100 flex items-center gap-2">
            <span>Learning Materials</span>
            <span className="text-xs font-mono font-normal bg-zinc-900 border border-zinc-800 text-zinc-400 px-2 py-0.5 rounded-full">
              {isLoading ? '로딩 중...' : `총 ${materials.length}건`}
            </span>
          </h2>
          <p className="text-xs text-zinc-400 mt-1">
            면접 준비에 활용하는 책, 강의, 문서 등 학습 자료를 관리합니다.
          </p>
        </div>
        <Link
          to="/learning-materials/new"
          className="inline-flex items-center justify-center space-x-2 px-4 py-2 bg-indigo-600 hover:bg-indigo-500 active:bg-indigo-700 text-white rounded text-sm font-medium transition-colors shadow-sm self-start sm:self-auto font-mono"
        >
          <Plus className="w-4 h-4" />
          <span>NEW_MATERIAL</span>
        </Link>
      </div>

      {/* Main Content */}
      {isLoading ? (
        <div className="flex flex-col items-center justify-center py-24 space-y-4">
          <div className="w-8 h-8 border-4 border-indigo-500 border-t-transparent rounded-full animate-spin"></div>
          <p className="text-zinc-400 text-xs font-mono uppercase tracking-wider">
            LOADING_LEARNING_MATERIALS...
          </p>
        </div>
      ) : error ? (
        <div className="bg-red-950/10 border border-red-900/30 p-8 rounded-lg text-center max-w-lg mx-auto my-12 space-y-3">
          <AlertCircle className="w-8 h-8 text-red-500 mx-auto" />
          <p className="text-red-400 text-sm font-semibold">학습 자료를 불러오는 중 오류가 발생했습니다.</p>
          <p className="text-zinc-500 text-xs font-mono whitespace-pre-wrap">{error.message}</p>
          <button
            type="button"
            onClick={() => void fetchMaterials()}
            className="mt-2 inline-flex items-center justify-center px-4 py-1.5 bg-zinc-800 hover:bg-zinc-700 text-zinc-200 text-xs font-mono rounded border border-zinc-700 transition-colors cursor-pointer"
          >
            RETRY
          </button>
        </div>
      ) : (
        <LearningMaterialTable materials={materials} />
      )}
    </div>
  );
};
