import React, { useCallback, useEffect, useRef, useState } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { Plus, AlertCircle, ChevronLeft, ChevronRight } from 'lucide-react';
import { getLearningMaterialsPage } from '../api/learningMaterialApi';
import type { LearningMaterialPageResponse } from '../types/learningMaterial';
import { LearningMaterialTable } from '../components/LearningMaterialTable';
import { getUserErrorMessage } from '../../../lib/api';
import { useDemoWritePolicy } from '../../demo-policy/DemoWritePolicyContext';

const DEFAULT_PAGE_SIZE = 10;

function parsePageParam(rawPage: string | null): number {
  if (!rawPage) return 0;
  const parsed = Number(rawPage);
  return Number.isInteger(parsed) && parsed >= 1 ? parsed - 1 : 0;
}

export const LearningMaterialListPage: React.FC = () => {
  const { canManageLearningMaterials } = useDemoWritePolicy();
  const [searchParams, setSearchParams] = useSearchParams();
  const currentPage = parsePageParam(searchParams.get('page'));

  const [pageData, setPageData] = useState<LearningMaterialPageResponse | null>(null);
  const [isLoading, setIsLoading] = useState<boolean>(true);
  const [error, setError] = useState<unknown>(null);

  const abortControllerRef = useRef<AbortController | null>(null);
  const latestRequestIdRef = useRef<number>(0);

  const updatePageParam = useCallback(
    (nextPage: number, replace = false) => {
      if (nextPage <= 0) {
        setSearchParams({}, { replace });
      } else {
        setSearchParams({ page: String(nextPage + 1) }, { replace });
      }
    },
    [setSearchParams]
  );

  const fetchMaterials = useCallback(
    async (page: number) => {
      abortControllerRef.current?.abort();
      const controller = new AbortController();
      abortControllerRef.current = controller;

      const requestId = ++latestRequestIdRef.current;
      setIsLoading(true);
      setError(null);

      try {
        const data = await getLearningMaterialsPage(page, DEFAULT_PAGE_SIZE, controller.signal);
        if (requestId !== latestRequestIdRef.current) {
          return;
        }

        if (data.totalPages > 0 && page >= data.totalPages) {
          updatePageParam(data.totalPages - 1, true);
          return;
        }
        if (data.totalPages === 0 && page > 0) {
          updatePageParam(0, true);
          return;
        }

        setPageData(data);
      } catch (err) {
        if (controller.signal.aborted || (err instanceof DOMException && err.name === 'AbortError')) {
          return;
        }
        if (requestId !== latestRequestIdRef.current) {
          return;
        }
        setError(err);
      } finally {
        if (requestId === latestRequestIdRef.current) {
          setIsLoading(false);
        }
      }
    },
    [updatePageParam]
  );

  useEffect(() => {
    void fetchMaterials(currentPage);
    return () => {
      abortControllerRef.current?.abort();
    };
  }, [fetchMaterials, currentPage]);

  const handlePageChange = (nextPage: number) => {
    if (nextPage < 0) return;
    if (pageData && (pageData.totalPages === 0 || nextPage >= pageData.totalPages)) return;
    updatePageParam(nextPage);
  };

  const items = pageData?.items ?? [];
  const totalElements = pageData?.totalElements ?? 0;
  const totalPages = pageData?.totalPages ?? 0;
  const serverPage = pageData?.page ?? currentPage;
  const displayPage = totalPages === 0 ? 0 : serverPage + 1;
  const displayTotalPages = totalPages;
  const isFirstPage = totalPages === 0 || serverPage <= 0;
  const isLastPage = totalPages === 0 || serverPage >= totalPages - 1;

  return (
    <div className="space-y-6">
      {/* Top Section */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <h2 className="text-xl font-bold tracking-tight text-zinc-100 flex items-center gap-2">
            <span>학습 자료</span>
            <span className="text-xs font-mono font-normal bg-zinc-900 border border-zinc-800 text-zinc-400 px-2 py-0.5 rounded-full">
              {pageData === null && isLoading ? '불러오는 중...' : `총 ${totalElements}건`}
            </span>
          </h2>
          <p className="text-xs text-zinc-400 mt-1">
            면접 준비에 활용하는 책, 강의, 문서 등 학습 자료를 관리합니다.
          </p>
        </div>
        {canManageLearningMaterials && (
          <Link
            to="/learning-materials/new"
            className="inline-flex items-center justify-center space-x-2 px-4 py-2 bg-indigo-600 hover:bg-indigo-500 active:bg-indigo-700 text-white rounded text-sm font-medium transition-colors shadow-sm self-start sm:self-auto"
          >
            <Plus className="w-4 h-4" />
            <span>학습 자료 등록</span>
          </Link>
        )}
      </div>

      {/* Main Content */}
      {isLoading && !pageData ? (
        <div className="flex flex-col items-center justify-center py-24 space-y-4">
          <div className="w-8 h-8 border-4 border-indigo-500 border-t-transparent rounded-full animate-spin"></div>
          <p className="text-zinc-400 text-xs">
            학습 자료를 불러오는 중입니다...
          </p>
        </div>
      ) : error ? (
        <div className="bg-red-950/10 border border-red-900/30 p-8 rounded-lg text-center max-w-lg mx-auto my-12 space-y-3">
          <AlertCircle className="w-8 h-8 text-red-500 mx-auto" />
          <p className="text-red-400 text-sm font-semibold">학습 자료를 불러오는 중 오류가 발생했습니다.</p>
          <p className="text-zinc-500 text-xs font-mono whitespace-pre-wrap">
            {getUserErrorMessage(error, '학습 자료 목록을 불러오는 중 오류가 발생했습니다.')}
          </p>
          <button
            type="button"
            onClick={() => void fetchMaterials(currentPage)}
            className="mt-2 inline-flex items-center justify-center px-4 py-1.5 bg-zinc-800 hover:bg-zinc-700 text-zinc-200 text-xs font-medium rounded border border-zinc-700 transition-colors cursor-pointer"
          >
            다시 시도
          </button>
        </div>
      ) : (
        <div className="space-y-4">
          <div className={isLoading ? 'opacity-60 transition-opacity pointer-events-none' : 'transition-opacity'}>
            <LearningMaterialTable
              materials={items}
              canCreate={canManageLearningMaterials}
            />
          </div>

          <div className="bg-zinc-900 border border-zinc-800 rounded-lg px-4 py-3 flex flex-col sm:flex-row sm:items-center sm:justify-between gap-3">
            <div className="text-xs text-zinc-400 flex items-center gap-2">
              <span>전체 {totalElements}건</span>
              <span className="text-zinc-700">|</span>
              <span>{displayPage} / {displayTotalPages} 페이지</span>
              {isLoading && (
                <span className="text-indigo-400 ml-2">불러오는 중...</span>
              )}
            </div>

            <div className="flex items-center justify-end gap-2">
              <button
                type="button"
                onClick={() => handlePageChange(serverPage - 1)}
                disabled={isFirstPage || isLoading}
                className="inline-flex items-center gap-1 px-3 py-1.5 bg-zinc-950 hover:bg-zinc-800 text-zinc-200 text-xs font-medium rounded border border-zinc-800 transition-colors disabled:opacity-40 disabled:cursor-not-allowed cursor-pointer"
              >
                <ChevronLeft className="w-3.5 h-3.5" />
                <span>이전</span>
              </button>
              <span className="px-2.5 py-1 bg-zinc-950 border border-zinc-800 rounded text-xs font-mono text-zinc-300">
                {displayPage} / {displayTotalPages}
              </span>
              <button
                type="button"
                onClick={() => handlePageChange(serverPage + 1)}
                disabled={isLastPage || isLoading}
                className="inline-flex items-center gap-1 px-3 py-1.5 bg-zinc-950 hover:bg-zinc-800 text-zinc-200 text-xs font-medium rounded border border-zinc-800 transition-colors disabled:opacity-40 disabled:cursor-not-allowed cursor-pointer"
              >
                <span>다음</span>
                <ChevronRight className="w-3.5 h-3.5" />
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
