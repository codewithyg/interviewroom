import React from 'react';
import { Link } from 'react-router-dom';
import { ExternalLink, Calendar, Star } from 'lucide-react';
import type { InterviewQuestionListItem } from '../types/question';
import { Badge } from '../../../components/ui/Badge';

interface QuestionTableProps {
  questions: InterviewQuestionListItem[];
  canEditQuestion: (questionId: number) => boolean;
  onToggleFavorite?: (question: InterviewQuestionListItem) => void;
  togglingFavoriteId?: number | null;
}


export const QuestionTable: React.FC<QuestionTableProps> = ({
  questions,
  canEditQuestion,
  onToggleFavorite,
  togglingFavoriteId = null,
}) => {
  const formatDate = (dateString: string) => {
    return new Date(dateString).toLocaleDateString('ko-KR', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
    });
  };

  if (questions.length === 0) {
    return (
      <div className="text-center py-12 bg-zinc-900/30 border border-zinc-800 border-dashed rounded-lg">
        <p className="text-zinc-500 text-sm">등록된 질문이 없습니다.</p>
        <Link
          to="/questions/new"
          className="mt-3 inline-flex items-center text-xs text-indigo-400 hover:text-indigo-300 font-medium"
        >
          첫 번째 질문 등록하기 &rarr;
        </Link>
      </div>
    );
  }

  return (
    <div className="bg-zinc-900 border border-zinc-800 rounded-lg overflow-hidden shadow-sm">
      <div className="overflow-x-auto">
        <table className="w-full text-left border-collapse">
          <thead>
            <tr className="bg-zinc-950/80 border-b border-zinc-800 text-xs text-zinc-400">
              <th className="py-3.5 pl-5 pr-4 font-semibold text-left whitespace-nowrap">질문</th>
              <th className="py-3.5 px-2.5 font-semibold text-center whitespace-nowrap">카테고리</th>
              <th className="py-3.5 px-2.5 font-semibold text-center whitespace-nowrap">질문 유형</th>
              <th className="py-3.5 px-2.5 font-semibold text-center whitespace-nowrap">난이도</th>
              <th className="py-3.5 px-2.5 font-semibold text-center whitespace-nowrap">복습 상태</th>
              <th className="py-3.5 px-2.5 font-semibold text-center whitespace-nowrap">즐겨찾기</th>
              <th className="py-3.5 px-3 font-semibold text-center whitespace-nowrap">등록일</th>
              <th className="py-3.5 pl-3 pr-5 font-semibold text-right whitespace-nowrap">관리</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-zinc-800/60 text-sm">
            {questions.map((q) => (
              <tr key={q.id} className="hover:bg-zinc-850/40 transition-colors duration-150 group">
                <td className="py-3.5 pl-5 pr-4 text-left align-middle min-w-[240px] max-w-[380px]">
                  <Link
                    to={`/questions/${q.id}`}
                    className="text-zinc-200 font-medium hover:text-indigo-400 transition-colors duration-150 leading-snug line-clamp-2 break-words"
                    title={q.question}
                  >
                    {q.question}
                  </Link>
                </td>
                <td className="py-3.5 px-2.5 text-center align-middle whitespace-nowrap">
                  <Badge type="category" value={q.category} />
                </td>
                <td className="py-3.5 px-2.5 text-center align-middle whitespace-nowrap">
                  <Badge type="type" value={q.questionType} />
                </td>
                <td className="py-3.5 px-2.5 text-center align-middle whitespace-nowrap">
                  <Badge type="difficulty" value={q.difficulty} />
                </td>
                <td className="py-3.5 px-2.5 text-center align-middle whitespace-nowrap">
                  <Badge type="reviewStatus" value={q.reviewStatus} />
                </td>
                <td className="py-3.5 px-2.5 text-center align-middle whitespace-nowrap">
                  {canEditQuestion(q.id) ? (
                    <button
                      type="button"
                      onClick={(e) => {
                        e.stopPropagation();
                        onToggleFavorite?.(q);
                      }}
                      disabled={togglingFavoriteId === q.id}
                      aria-pressed={q.favorite}
                      aria-label={q.favorite ? '즐겨찾기 해제' : '즐겨찾기 설정'}
                      title={q.favorite ? '즐겨찾기 해제' : '즐겨찾기 설정'}
                      className="inline-flex items-center justify-center p-1.5 rounded hover:bg-zinc-800 transition-colors disabled:opacity-50 disabled:cursor-not-allowed cursor-pointer"
                    >
                      <Star
                        className={`w-4 h-4 transition-colors ${
                          q.favorite
                            ? 'fill-amber-400 text-amber-400'
                            : 'text-zinc-600 hover:text-amber-400'
                        }`}
                      />
                    </button>
                  ) : q.favorite ? (
                    <Star
                      className="w-4 h-4 fill-amber-400 text-amber-400 mx-auto"
                      aria-label="즐겨찾기됨"
                    />
                  ) : (
                    <span className="text-zinc-600 text-xs">-</span>
                  )}
                </td>
                <td className="py-3.5 px-3 text-center align-middle text-zinc-400 font-mono text-xs whitespace-nowrap tabular-nums">
                  <span className="inline-flex items-center justify-center gap-1.5">
                    <Calendar className="w-3.5 h-3.5 text-zinc-600 shrink-0" />
                    {formatDate(q.createdAt)}
                  </span>
                </td>
                <td className="py-3.5 pl-3 pr-5 text-right align-middle whitespace-nowrap">
                  <Link
                    to={`/questions/${q.id}`}
                    className="inline-flex items-center gap-1 text-xs text-indigo-400 hover:text-indigo-300 font-medium bg-indigo-500/10 group-hover:bg-indigo-500/15 border border-indigo-500/20 px-2.5 py-1 rounded transition-colors duration-150"
                  >
                    <span>상세 보기</span>
                    <ExternalLink className="w-3 h-3" />
                  </Link>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
};
