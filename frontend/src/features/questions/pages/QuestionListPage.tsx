import React, { useCallback, useEffect, useRef, useState } from 'react';
import { Link } from 'react-router-dom';
import { Plus, HelpCircle, AlertCircle, SearchX, ChevronLeft, ChevronRight, ArrowUpDown } from 'lucide-react';
import { QuestionTable } from '../components/QuestionTable';
import { QuestionSearchFilter } from '../components/QuestionSearchFilter';
import type { InterviewQuestionListItem, QuestionPageResponse } from '../types/question';
import type { QuestionSearchCondition, QuestionSort } from '../types/questionSearch';
import { getQuestionsPage, updateQuestionFavorite } from '../api/questionApi';
import { isForbiddenError } from '../../../lib/api';
import { useDemoWritePolicy } from '../../demo-policy/DemoWritePolicyContext';

const DEFAULT_PAGE_SIZE = 10;
const DEFAULT_SORT: QuestionSort = 'latest';

const EMPTY_SEARCH_CONDITION: QuestionSearchCondition = {
  keyword: '',
  category: '',
  difficulty: '',
  questionType: '',
  favoriteOnly: false,
  reviewStatus: '',
};

export const QuestionListPage: React.FC = () => {
  const { canEditQuestion, refreshPolicy } = useDemoWritePolicy();
  const [appliedCondition, setAppliedCondition] = useState<QuestionSearchCondition>(EMPTY_SEARCH_CONDITION);
  const [sort, setSort] = useState<QuestionSort>(DEFAULT_SORT);
  const [currentPage, setCurrentPage] = useState<number>(0);
  const [pageData, setPageData] = useState<QuestionPageResponse | null>(null);
  const [isLoading, setIsLoading] = useState<boolean>(true);
  const [error, setError] = useState<Error | null>(null);
  const [actionError, setActionError] = useState<string | null>(null);
  const [togglingFavoriteId, setTogglingFavoriteId] = useState<number | null>(null);
  const [filterResetKey, setFilterResetKey] = useState<number>(0);

  const latestRequestIdRef = useRef<number>(0);
  const abortControllerRef = useRef<AbortController | null>(null);

  const fetchQuestionsPage = useCallback(
    async (condition: QuestionSearchCondition, page: number, sortOption: QuestionSort) => {
      abortControllerRef.current?.abort();
      const controller = new AbortController();
      abortControllerRef.current = controller;

      const requestId = ++latestRequestIdRef.current;
      setIsLoading(true);
      setError(null);

      try {
        const data = await getQuestionsPage(
          condition,
          page,
          DEFAULT_PAGE_SIZE,
          sortOption,
          controller.signal
        );
        if (requestId !== latestRequestIdRef.current) {
          return;
        }
        setPageData(data);
        setCurrentPage(data.page);
      } catch (err) {
        if (controller.signal.aborted || (err instanceof DOMException && err.name === 'AbortError')) {
          return;
        }
        if (requestId !== latestRequestIdRef.current) {
          return;
        }
        setError(err instanceof Error ? err : new Error('질문 목록을 불러오는 중 오류가 발생했습니다.'));
      } finally {
        if (requestId === latestRequestIdRef.current) {
          setIsLoading(false);
        }
      }
    },
    []
  );

  useEffect(() => {
    void fetchQuestionsPage(EMPTY_SEARCH_CONDITION, 0, DEFAULT_SORT);
    return () => {
      abortControllerRef.current?.abort();
    };
  }, [fetchQuestionsPage]);

  const handleSearch = (condition: QuestionSearchCondition) => {
    setAppliedCondition(condition);
    setCurrentPage(0);
    void fetchQuestionsPage(condition, 0, sort);
  };

  const handleReset = () => {
    setAppliedCondition(EMPTY_SEARCH_CONDITION);
    setCurrentPage(0);
    setFilterResetKey((prev) => prev + 1);
    void fetchQuestionsPage(EMPTY_SEARCH_CONDITION, 0, sort);
  };

  const handleSortChange = (nextSort: QuestionSort) => {
    setSort(nextSort);
    setCurrentPage(0);
    void fetchQuestionsPage(appliedCondition, 0, nextSort);
  };

  const handlePageChange = (nextPage: number) => {
    if (nextPage < 0) return;
    if (pageData && (pageData.totalPages === 0 || nextPage >= pageData.totalPages)) return;
    setCurrentPage(nextPage);
    void fetchQuestionsPage(appliedCondition, nextPage, sort);
  };

  const handleToggleFavorite = async (question: InterviewQuestionListItem) => {
    if (togglingFavoriteId !== null) return;
    setTogglingFavoriteId(question.id);
    setActionError(null);

    try {
      const updated = await updateQuestionFavorite(question.id, !question.favorite);

      if (appliedCondition.favoriteOnly && !updated.favorite) {
        const refreshed = await getQuestionsPage(
          appliedCondition,
          currentPage,
          DEFAULT_PAGE_SIZE,
          sort
        );
        if (refreshed.totalPages > 0 && currentPage >= refreshed.totalPages) {
          const fallbackPage = refreshed.totalPages - 1;
          const fallbackData = await getQuestionsPage(
            appliedCondition,
            fallbackPage,
            DEFAULT_PAGE_SIZE,
            sort
          );
          setPageData(fallbackData);
          setCurrentPage(fallbackData.page);
        } else {
          setPageData(refreshed);
          setCurrentPage(refreshed.page);
        }
      } else {
        setPageData((prev) =>
          prev
            ? {
                ...prev,
                items: prev.items.map((item) =>
                  item.id === question.id
                    ? { ...item, favorite: updated.favorite, reviewStatus: updated.reviewStatus }
                    : item
                ),
              }
            : prev
        );
      }
    } catch (err) {
      if (isForbiddenError(err)) {
        void refreshPolicy();
      }
      setActionError(
        err instanceof Error ? err.message : '즐겨찾기 상태를 변경하는 중 오류가 발생했습니다.'
      );
    } finally {
      setTogglingFavoriteId(null);
    }
  };

  const items = pageData?.items ?? [];
  const totalElements = pageData?.totalElements ?? 0;
  const totalPages = pageData?.totalPages ?? 0;
  const serverPage = pageData?.page ?? currentPage;
  const displayPage = totalPages === 0 ? 0 : serverPage + 1;
  const displayTotalPages = totalPages;
  const isFirstPage = totalPages === 0 || serverPage <= 0;
  const isLastPage = totalPages === 0 || serverPage >= totalPages - 1;
  const hasActiveFilter = Boolean(
    appliedCondition.keyword.trim() ||
    appliedCondition.category ||
    appliedCondition.difficulty ||
    appliedCondition.questionType ||
    appliedCondition.favoriteOnly ||
    appliedCondition.reviewStatus
  );

  return (
    <div className="space-y-6">
      {/* Top Section */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <h2 className="text-xl font-bold tracking-tight text-zinc-100 flex items-center gap-2">
            <span>면접 질문</span>
            <span className="text-xs font-mono font-normal bg-zinc-900 border border-zinc-800 text-zinc-400 px-2 py-0.5 rounded-full">
              {pageData === null && isLoading
                ? '불러오는 중...'
                : hasActiveFilter
                  ? `검색 결과 ${totalElements}건`
                  : `총 ${totalElements}건`}
            </span>
          </h2>
          <p className="text-xs text-zinc-400 mt-1">
            등록된 전체 면접 질문 목록을 한눈에 조회하고 관리합니다.
          </p>
        </div>
        <Link
          to="/questions/new"
          className="inline-flex items-center justify-center space-x-2 px-4 py-2 bg-indigo-600 hover:bg-indigo-500 active:bg-indigo-700 text-white rounded text-sm font-medium transition-colors shadow-sm self-start sm:self-auto"
        >
          <Plus className="w-4 h-4" />
          <span>질문 등록</span>
        </Link>
      </div>

      {/* Search and Filter Panel */}
      <QuestionSearchFilter
        key={filterResetKey}
        onSearch={handleSearch}
        onReset={handleReset}
      />

      {/* Sort & Summary Bar */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-3">
        <div className="text-xs text-zinc-400">
          {pageData ? (
            hasActiveFilter ? (
              <span>검색 결과 {totalElements}건</span>
            ) : (
              <span>전체 {totalElements}건</span>
            )
          ) : (
            <span>목록을 불러오는 중...</span>
          )}
        </div>
        <div className="flex items-center gap-2 self-end sm:self-auto">
          <label
            htmlFor="question-sort"
            className="inline-flex items-center gap-1.5 text-xs font-semibold text-zinc-400 whitespace-nowrap"
          >
            <ArrowUpDown className="w-3.5 h-3.5 text-zinc-500" />
            <span>정렬</span>
          </label>
          <select
            id="question-sort"
            name="sort"
            value={sort}
            onChange={(e) => handleSortChange(e.target.value as QuestionSort)}
            className="bg-zinc-900 border border-zinc-800 text-zinc-200 text-xs sm:text-sm rounded px-3 py-1.5 focus:outline-none focus:border-indigo-500 focus:ring-1 focus:ring-indigo-500 transition-colors cursor-pointer"
          >
            <option value="latest">최신 등록순</option>
            <option value="oldest">오래된 등록순</option>
          </select>
        </div>
      </div>

      {/* Main Content */}
      {isLoading && !pageData ? (
        <div className="flex flex-col items-center justify-center py-24 space-y-4">
          <div className="w-8 h-8 border-4 border-indigo-500 border-t-transparent rounded-full animate-spin"></div>
          <p className="text-zinc-400 text-xs">질문 목록을 불러오는 중...</p>
        </div>
      ) : error ? (
        <div className="bg-red-950/10 border border-red-900/30 p-8 rounded-lg text-center max-w-lg mx-auto my-12 space-y-3">
          <AlertCircle className="w-8 h-8 text-red-500 mx-auto" />
          <p className="text-red-400 text-sm font-semibold">데이터를 불러오는 중 오류가 발생했습니다.</p>
          <p className="text-zinc-500 text-xs font-mono whitespace-pre-wrap">{error.message}</p>
          <button
            type="button"
            onClick={() => void fetchQuestionsPage(appliedCondition, currentPage, sort)}
            className="mt-2 inline-flex items-center justify-center px-4 py-1.5 bg-zinc-800 hover:bg-zinc-700 text-zinc-200 text-xs font-medium rounded border border-zinc-700 transition-colors cursor-pointer"
          >
            다시 시도
          </button>
        </div>
      ) : (
        <div className="space-y-4">
          {actionError && (
            <div className="p-3 bg-red-950/30 border border-red-900/50 rounded text-xs text-red-400 font-mono">
              {actionError}
            </div>
          )}
          {hasActiveFilter && items.length === 0 ? (
            <div className="text-center py-16 bg-zinc-900/30 border border-zinc-800 border-dashed rounded-lg flex flex-col items-center justify-center space-y-3">
              <SearchX className="w-8 h-8 text-zinc-500" />
              <div className="space-y-1">
                <p className="text-zinc-400 text-sm font-medium">검색 결과가 없습니다.</p>
                <p className="text-zinc-500 text-xs">검색 조건을 다르게 설정하여 다시 검색해 보세요.</p>
              </div>
              <button
                onClick={handleReset}
                className="inline-flex items-center justify-center px-3.5 py-1.5 bg-zinc-800 hover:bg-zinc-700 text-zinc-300 text-xs font-medium rounded border border-zinc-700 transition-colors cursor-pointer"
              >
                검색 조건 초기화
              </button>
            </div>
          ) : (
            <div className={isLoading ? 'opacity-60 transition-opacity pointer-events-none' : 'transition-opacity'}>
              <QuestionTable
                questions={items}
                canEditQuestion={canEditQuestion}
                onToggleFavorite={handleToggleFavorite}
                togglingFavoriteId={togglingFavoriteId}
              />
            </div>
          )}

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

      {/* Quick Tips or Guides */}
      <div className="bg-zinc-900/50 border border-zinc-800 p-4 rounded-lg flex items-start space-x-3 text-xs text-zinc-500">
        <HelpCircle className="w-4.5 h-4.5 text-zinc-400 shrink-0 mt-0.5" />
        <div className="space-y-1">
          <p className="font-semibold text-zinc-400">상세 보기 안내</p>
          <p>질문의 세부 내용과 모범 답안을 확인하려면 목록 우측의 '상세 보기' 버튼을 누르거나 질문 제목을 클릭하세요. 상세 페이지에서 질문을 수정하거나 삭제할 수 있습니다.</p>
        </div>
      </div>
    </div>
  );
};
