import React, { useCallback, useEffect, useRef, useState } from 'react';
import { Link } from 'react-router-dom';
import { Plus, ArrowRight, HelpCircle, AlertCircle, FileText, Calendar } from 'lucide-react';
import { getQuestionSummary } from '../api/questionApi';
import type { QuestionSummaryResponse } from '../types/question';
import { getUserErrorMessage } from '../../../lib/api';
import { StatCard } from '../../../components/ui/StatCard';
import { QuestionSummaryCards } from '../components/QuestionSummaryCards';
import { Badge } from '../../../components/ui/Badge';

export const DashboardPage: React.FC = () => {
  const [summary, setSummary] = useState<QuestionSummaryResponse | null>(null);
  const [isLoading, setIsLoading] = useState<boolean>(true);
  const [error, setError] = useState<Error | null>(null);

  const abortControllerRef = useRef<AbortController | null>(null);

  const fetchSummary = useCallback(async () => {
    abortControllerRef.current?.abort();
    const controller = new AbortController();
    abortControllerRef.current = controller;

    setIsLoading(true);
    setError(null);
    try {
      const data = await getQuestionSummary(controller.signal);
      if (controller.signal.aborted) {
        return;
      }
      setSummary(data);
    } catch (err) {
      if (controller.signal.aborted || (err instanceof DOMException && err.name === 'AbortError')) {
        return;
      }
      setError(
        err instanceof Error
          ? new Error(getUserErrorMessage(err, '대시보드 데이터를 불러오는 중 오류가 발생했습니다.'))
          : new Error('대시보드 데이터를 불러오는 중 오류가 발생했습니다.')
      );
    } finally {
      if (!controller.signal.aborted) {
        setIsLoading(false);
      }
    }
  }, []);

  useEffect(() => {
    void fetchSummary();
    return () => {
      abortControllerRef.current?.abort();
    };
  }, [fetchSummary]);

  if (isLoading) {
    return (
      <div className="flex flex-col items-center justify-center py-24 space-y-4">
        <div className="w-8 h-8 border-4 border-indigo-500 border-t-transparent rounded-full animate-spin"></div>
        <p className="text-zinc-400 text-xs">대시보드 데이터를 불러오는 중...</p>
      </div>
    );
  }

  if (error || !summary) {
    return (
      <div className="bg-red-950/10 border border-red-900/30 p-8 rounded-lg text-center max-w-lg mx-auto my-16 space-y-3">
        <AlertCircle className="w-8 h-8 text-red-500 mx-auto" />
        <p className="text-red-400 text-sm font-semibold">데이터를 불러오는 중 오류가 발생했습니다.</p>
        <p className="text-zinc-500 text-xs font-mono whitespace-pre-wrap">
          {error?.message ?? '대시보드 데이터를 불러오는 중 오류가 발생했습니다.'}
        </p>
        <button
          type="button"
          onClick={() => void fetchSummary()}
          className="mt-2 inline-flex items-center justify-center px-4 py-1.5 bg-zinc-800 hover:bg-zinc-700 text-zinc-200 text-xs font-medium rounded border border-zinc-700 transition-colors cursor-pointer"
        >
          다시 시도
        </button>
      </div>
    );
  }

  const recentQuestions = summary.recentQuestions;

  // Stats calculation
  const totalCount = summary.totalCount;
  const expectedCount = summary.questionTypeCounts.EXPECTED ?? 0;
  const actualCount = summary.questionTypeCounts.ACTUAL ?? 0;

  const formatDate = (dateString: string) => {
    return new Date(dateString).toLocaleDateString('ko-KR', {
      month: '2-digit',
      day: '2-digit',
    });
  };

  return (
    <div className="space-y-8">
      {/* Top Banner/Welcome */}
      <div className="bg-gradient-to-r from-indigo-950/20 via-zinc-900 to-zinc-900 border border-zinc-800 rounded-lg p-6 flex flex-col md:flex-row md:items-center justify-between gap-4">
        <div>
          <h2 className="text-xl font-bold tracking-tight text-zinc-100">면접 준비 현황</h2>
          <p className="text-xs text-zinc-400 mt-1">
            면접 질문을 기록하고 난이도와 유형으로 필터링해 보세요.
          </p>
        </div>
        <Link
          to="/questions/new"
          className="inline-flex items-center justify-center space-x-2 px-4 py-2 bg-indigo-600 hover:bg-indigo-500 active:bg-indigo-700 text-white rounded text-sm font-medium transition-colors shadow-sm self-start md:self-auto"
        >
          <Plus className="w-4 h-4" />
          <span>질문 등록</span>
        </Link>
      </div>

      {/* Stats Cards Section */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
        <StatCard
          title="전체 질문"
          value={totalCount}
          description="전체 등록된 질문 건수"
          icon={FileText}
          iconColor="text-indigo-400"
        />
        <StatCard
          title="예상 질문"
          value={expectedCount}
          description="출제 예상 질문"
          icon={HelpCircle}
          iconColor="text-sky-400"
        />
        <StatCard
          title="실제 질문"
          value={actualCount}
          description="실제 면접 기출 질문"
          icon={AlertCircle}
          iconColor="text-violet-400"
        />
      </div>

      {/* Summary Charts Component */}
      <QuestionSummaryCards
        totalCount={summary.totalCount}
        categoryCounts={summary.categoryCounts}
        difficultyCounts={summary.difficultyCounts}
      />

      {/* Recent Questions Panel */}
      <div className="bg-zinc-900 border border-zinc-800 rounded-lg p-6">
        <div className="flex items-center justify-between mb-4">
          <h3 className="text-sm font-semibold text-zinc-400">
            최근 등록 질문
          </h3>
          <Link
            to="/questions"
            className="text-xs text-indigo-400 hover:text-indigo-300 flex items-center gap-1 font-medium transition-colors"
          >
            <span>전체 보기</span>
            <ArrowRight className="w-3.5 h-3.5" />
          </Link>
        </div>

        {recentQuestions.length === 0 ? (
          <div className="text-center py-8 border border-dashed border-zinc-800 rounded">
            <span className="text-zinc-500 text-xs">최근 등록된 질문이 없습니다.</span>
          </div>
        ) : (
          <div className="divide-y divide-zinc-800/50">
            {recentQuestions.map((q) => (
              <div
                key={q.id}
                className="py-3.5 flex items-center justify-between hover:bg-zinc-850/20 px-2 rounded-md transition-colors group"
              >
                <div className="flex items-center space-x-4 min-w-0 pr-4">
                  <span className="font-mono text-xs text-zinc-650 shrink-0">
                    #{String(q.id).padStart(3, '0')}
                  </span>
                  <div className="min-w-0">
                    <Link
                      to={`/questions/${q.id}`}
                      className="text-sm font-medium text-zinc-200 hover:text-indigo-400 transition-colors block truncate"
                    >
                      {q.question}
                    </Link>
                    <div className="flex items-center gap-2 mt-1.5">
                      <Badge type="category" value={q.category} />
                      <Badge type="difficulty" value={q.difficulty} />
                      <Badge type="type" value={q.questionType} />
                    </div>
                  </div>
                </div>
                <div className="flex items-center space-x-3 shrink-0">
                  <span className="text-xs font-mono text-zinc-500 flex items-center gap-1">
                    <Calendar className="w-3 h-3 text-zinc-600" />
                    {formatDate(q.createdAt)}
                  </span>
                  <Link
                    to={`/questions/${q.id}`}
                    className="text-xs text-zinc-400 hover:text-indigo-400"
                  >
                    상세 보기 &rarr;
                  </Link>
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
};

