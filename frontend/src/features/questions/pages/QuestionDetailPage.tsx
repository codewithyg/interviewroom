import React, { useState, useEffect, useCallback, useRef } from 'react';
import { useParams, Link, useNavigate } from 'react-router-dom';
import { ArrowLeft, Edit2, Trash2, Calendar, Clock, Terminal, Star, History } from 'lucide-react';
import { Badge } from '../../../components/ui/Badge';
import { ResourceErrorState } from '../../../components/ResourceErrorState';
import { QuestionLearningMaterialsSection } from '../components/QuestionLearningMaterialsSection';
import { getUserErrorMessage, isForbiddenError, isNotFoundError } from '../../../lib/api';
import { useDemoWritePolicy } from '../../demo-policy/DemoWritePolicyContext';
import {
  getQuestion,
  deleteQuestion as deleteQuestionApi,
  updateQuestionFavorite,
  updateQuestionReviewStatus,
} from '../api/questionApi';
import {
  REVIEW_STATUSES,
  REVIEW_STATUS_LABELS,
  type InterviewQuestionDetail,
  type ReviewStatus,
} from '../types/question';

export const QuestionDetailPage: React.FC = () => {
  const { id } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const { canEditQuestion, refreshPolicy } = useDemoWritePolicy();

  const questionId = Number(id);
  const isValidId = Number.isInteger(questionId) && questionId > 0;
  const [question, setQuestion] = useState<InterviewQuestionDetail | null>(null);
  const [isLoading, setIsLoading] = useState<boolean>(true);
  const [error, setError] = useState<unknown>(null);
  const [actionError, setActionError] = useState<string | null>(null);
  const [isUpdatingFavorite, setIsUpdatingFavorite] = useState<boolean>(false);
  const [isUpdatingReviewStatus, setIsUpdatingReviewStatus] = useState<boolean>(false);
  const [isDeleting, setIsDeleting] = useState<boolean>(false);

  const abortControllerRef = useRef<AbortController | null>(null);

  const fetchQuestion = useCallback(async () => {
    if (!isValidId) {
      setIsLoading(false);
      setQuestion(null);
      setError(null);
      return;
    }

    abortControllerRef.current?.abort();
    const controller = new AbortController();
    abortControllerRef.current = controller;

    setIsLoading(true);
    setError(null);
    try {
      const data = await getQuestion(questionId, controller.signal);
      setQuestion(data);
    } catch (err) {
      if (controller.signal.aborted || (err instanceof DOMException && err.name === 'AbortError')) {
        return;
      }
      setError(err);
    } finally {
      if (!controller.signal.aborted) {
        setIsLoading(false);
      }
    }
  }, [isValidId, questionId]);

  useEffect(() => {
    void fetchQuestion();
    return () => {
      abortControllerRef.current?.abort();
    };
  }, [fetchQuestion]);

  const handleDelete = async () => {
    if (window.confirm('정말로 이 질문을 삭제하시겠습니까?')) {
      setIsDeleting(true);
      setActionError(null);
      try {
        await deleteQuestionApi(questionId);
        await refreshPolicy();
        navigate('/questions');
      } catch (err) {
        if (isForbiddenError(err)) {
          void refreshPolicy();
        }
        setActionError(getUserErrorMessage(err, '질문을 삭제하는 데 실패했습니다.'));
        setIsDeleting(false);
      }
    }
  };

  const handleToggleFavorite = async () => {
    if (!question || isUpdatingFavorite) return;
    setIsUpdatingFavorite(true);
    setActionError(null);
    try {
      const updated = await updateQuestionFavorite(question.id, !question.favorite);
      setQuestion(updated);
    } catch (err) {
      if (isForbiddenError(err)) {
        void refreshPolicy();
      }
      setActionError(
        err instanceof Error ? err.message : '즐겨찾기 상태를 변경하는 데 실패했습니다.'
      );
    } finally {
      setIsUpdatingFavorite(false);
    }
  };

  const handleReviewStatusChange = async (e: React.ChangeEvent<HTMLSelectElement>) => {
    if (!question || isUpdatingReviewStatus) return;
    const nextStatus = e.target.value as ReviewStatus;
    setIsUpdatingReviewStatus(true);
    setActionError(null);
    try {
      const updated = await updateQuestionReviewStatus(question.id, nextStatus);
      setQuestion(updated);
    } catch (err) {
      if (isForbiddenError(err)) {
        void refreshPolicy();
      }
      setActionError(
        err instanceof Error ? err.message : '복습 상태를 변경하는 데 실패했습니다.'
      );
    } finally {
      setIsUpdatingReviewStatus(false);
    }
  };

  const formatDate = (dateString: string) => {
    return new Date(dateString).toLocaleDateString('ko-KR', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit',
    });
  };

  if (isLoading) {
    return (
      <div className="flex flex-col items-center justify-center py-24 space-y-4">
        <div className="w-8 h-8 border-4 border-indigo-500 border-t-transparent rounded-full animate-spin"></div>
        <p className="text-zinc-400 text-xs">질문 상세 정보를 불러오는 중...</p>
      </div>
    );
  }

  if (!isValidId || error || !question) {
    const isNotFound = !isValidId || isNotFoundError(error);
    return (
      <ResourceErrorState
        isNotFound={isNotFound}
        notFoundTitle="질문을 찾을 수 없음"
        notFoundDescription="요청하신 질문을 찾을 수 없거나 이미 삭제되었습니다."
        errorMessage={getUserErrorMessage(error, '질문 상세 정보를 불러오는 중 오류가 발생했습니다.')}
        backTo="/questions"
        backLabel="면접 질문 목록으로"
        onRetry={() => void fetchQuestion()}
      />
    );
  }

  const canEdit = canEditQuestion(question.id);

  return (
    <div className="space-y-6 max-w-4xl w-full mx-auto">
      {/* Back navigation */}
      <Link
        to="/questions"
        className="inline-flex items-center space-x-2 text-xs text-zinc-550 hover:text-zinc-300 transition-colors"
      >
        <ArrowLeft className="w-4 h-4" />
        <span>목록으로</span>
      </Link>

      {/* Main Detail Card */}
      <div className="bg-zinc-900 border border-zinc-800 rounded-lg p-6 md:p-8 space-y-6 shadow-sm">
        {/* Header Metadata */}
        <div className="flex flex-wrap items-center gap-3 border-b border-zinc-800 pb-5">
          <Badge type="category" value={question.category} />
          <Badge type="difficulty" value={question.difficulty} />
          <Badge type="type" value={question.questionType} />
          <Badge type="reviewStatus" value={question.reviewStatus} />

          <div className="ml-auto flex flex-wrap items-center gap-4 text-xs font-mono text-zinc-500">
            <span className="flex items-center gap-1">
              <Calendar className="w-3.5 h-3.5" />
              등록일: {formatDate(question.createdAt)}
            </span>
            {question.updatedAt !== question.createdAt && (
              <span className="flex items-center gap-1">
                <Clock className="w-3.5 h-3.5" />
                수정일: {formatDate(question.updatedAt)}
              </span>
            )}
          </div>
        </div>

        {/* Review Management Bar */}
        <div className="bg-zinc-950/70 border border-zinc-800/80 rounded-md p-4 flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
          {canEdit && (
            <div className="flex flex-wrap items-center gap-3">
              <button
                type="button"
                onClick={handleToggleFavorite}
                disabled={isUpdatingFavorite}
                aria-pressed={question.favorite}
                aria-label={question.favorite ? '즐겨찾기 해제' : '즐겨찾기 설정'}
                className={`inline-flex items-center gap-1.5 px-3 py-1.5 rounded border text-xs font-medium transition-colors cursor-pointer disabled:opacity-50 disabled:cursor-not-allowed ${
                  question.favorite
                    ? 'bg-amber-500/10 border-amber-500/30 text-amber-300 hover:bg-amber-500/20'
                    : 'bg-zinc-900 border-zinc-800 text-zinc-300 hover:border-zinc-700 hover:text-zinc-100'
                }`}
              >
                <Star
                  className={`w-3.5 h-3.5 ${
                    question.favorite ? 'fill-amber-400 text-amber-400' : 'text-zinc-500'
                  }`}
                />
                <span>{question.favorite ? '즐겨찾기됨' : '즐겨찾기'}</span>
              </button>

              <div className="flex items-center gap-2">
                <label
                  htmlFor="detail-review-status"
                  className="text-xs font-semibold text-zinc-400 whitespace-nowrap"
                >
                  복습 상태
                </label>
                <select
                  id="detail-review-status"
                  name="reviewStatus"
                  value={question.reviewStatus}
                  onChange={handleReviewStatusChange}
                  disabled={isUpdatingReviewStatus}
                  className="bg-zinc-900 border border-zinc-800 text-zinc-200 text-xs rounded px-3 py-1.5 focus:outline-none focus:border-indigo-500 focus:ring-1 focus:ring-indigo-500 transition-colors cursor-pointer disabled:opacity-50 disabled:cursor-not-allowed"
                >
                  {REVIEW_STATUSES.map((status) => (
                    <option key={status} value={status}>
                      {REVIEW_STATUS_LABELS[status]}
                    </option>
                  ))}
                </select>
              </div>
            </div>
          )}

          <div className="flex items-center gap-1.5 text-xs font-mono text-zinc-400">
            <History className="w-3.5 h-3.5 text-zinc-500" />
            <span>
              마지막 복습:{' '}
              {question.lastReviewedAt
                ? formatDate(question.lastReviewedAt)
                : '복습 기록 없음'}
            </span>
          </div>
        </div>

        {actionError && (
          <div className="p-3 bg-red-950/30 border border-red-900/50 rounded text-xs text-red-400 font-mono">
            {actionError}
          </div>
        )}

        {/* Question Area */}
        <div className="space-y-2">
          <span className="text-xs font-semibold text-indigo-400">
            질문
          </span>
          <h2 className="text-lg md:text-xl font-bold text-zinc-100 tracking-tight leading-relaxed">
            {question.question}
          </h2>
        </div>

        {/* Answer Area */}
        <div className="space-y-2">
          <div className="flex items-center justify-between">
            <span className="text-xs font-semibold text-emerald-400">
              답변
            </span>
            <div className="flex items-center space-x-1.5 text-zinc-600 text-[10px]">
              <Terminal className="w-3.5 h-3.5" />
              <span>텍스트 / 마크다운</span>
            </div>
          </div>
          <div className="bg-zinc-950 border border-zinc-850 p-6 rounded-md font-mono text-sm leading-relaxed text-zinc-300 overflow-x-auto whitespace-pre-wrap">
            {question.answer}
          </div>
        </div>

        {/* Action Buttons */}
        {canEdit && (
          <div className="flex items-center justify-end space-x-3 pt-6 border-t border-zinc-800/60">
            <button
              onClick={handleDelete}
              disabled={isDeleting}
              className="inline-flex items-center gap-1.5 px-4 py-2 border border-red-900/30 hover:border-red-500/50 hover:bg-red-950/20 active:bg-red-950/40 text-red-400 hover:text-red-300 rounded text-xs font-medium transition-all duration-150 disabled:opacity-50 disabled:cursor-not-allowed cursor-pointer"
            >
              <Trash2 className="w-3.5 h-3.5" />
              <span>{isDeleting ? '삭제 중...' : '삭제'}</span>
            </button>
            <Link
              to={`/questions/${question.id}/edit`}
              className="inline-flex items-center gap-1.5 px-4 py-2 bg-zinc-800 hover:bg-zinc-700 active:bg-zinc-750 border border-zinc-700 hover:border-zinc-650 text-zinc-200 hover:text-zinc-100 rounded text-xs font-medium transition-all duration-150"
            >
              <Edit2 className="w-3.5 h-3.5" />
              <span>수정</span>
            </Link>
          </div>
        )}
      </div>

      {/* Learning Materials Section */}
      <QuestionLearningMaterialsSection questionId={question.id} />
    </div>
  );
};

