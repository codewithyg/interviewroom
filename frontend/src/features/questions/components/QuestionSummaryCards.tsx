import React from 'react';
import { CATEGORIES, DIFFICULTIES } from '../types/question';
import type { Category, Difficulty } from '../types/question';
import { Badge } from '../../../components/ui/Badge';

interface QuestionSummaryCardsProps {
  totalCount: number;
  categoryCounts: Record<Category, number>;
  difficultyCounts: Record<Difficulty, number>;
}


export const QuestionSummaryCards: React.FC<QuestionSummaryCardsProps> = ({
  totalCount,
  categoryCounts,
  difficultyCounts,
}) => {
  // Calculate category stats
  const categoryStats = CATEGORIES.map(category => {
    const count = categoryCounts[category] ?? 0;
    return { category, count };
  }).sort((a, b) => b.count - a.count); // sort by count descending

  // Calculate difficulty stats
  const difficultyStats = DIFFICULTIES.map(difficulty => {
    const count = difficultyCounts[difficulty] ?? 0;
    return { difficulty, count };
  });

  const maxCategoryCount = Math.max(...categoryStats.map(s => s.count), 1);
  const totalQuestions = totalCount || 1;

  return (
    <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
      {/* Category Stats */}
      <div className="bg-zinc-900 border border-zinc-800 rounded-lg p-6">
        <h3 className="text-sm font-semibold text-zinc-400 mb-4">
          카테고리별 질문
        </h3>
        <div className="space-y-3.5">
          {categoryStats.map(({ category, count }) => {
            const percentage = (count / maxCategoryCount) * 100;
            const overallPercentage = Math.round((count / totalQuestions) * 100);

            return (
              <div key={category} className="space-y-1.5">
                <div className="flex justify-between items-center text-xs">
                  <div className="flex items-center space-x-2">
                    <Badge type="category" value={category} />
                  </div>
                  <div className="flex items-center gap-1 font-mono tabular-nums text-zinc-400">
                    <span>{count}</span>
                    <span className="inline-block w-[6ch] text-right text-[10px] text-zinc-600">
                      ({overallPercentage}%)
                    </span>
                  </div>
                </div>
                <div className="h-1.5 w-full bg-zinc-950 rounded-full overflow-hidden border border-zinc-800/50">
                  <div
                    className="h-full bg-indigo-500 rounded-full transition-all duration-500"
                    style={{ width: `${percentage}%` }}
                  ></div>
                </div>
              </div>
            );
          })}
        </div>
      </div>

      {/* Difficulty Stats */}
      <div className="bg-zinc-900 border border-zinc-800 rounded-lg p-6 flex flex-col justify-between">
        <div>
          <h3 className="text-sm font-semibold text-zinc-400 mb-4">
            난이도별 질문
          </h3>
          <div className="space-y-3">
            {difficultyStats.map(({ difficulty, count }) => {
              const percentage = Math.round((count / totalQuestions) * 100);
              let barColor = 'bg-teal-500';
              if (difficulty === 'NORMAL') barColor = 'bg-amber-500';
              if (difficulty === 'HARD') barColor = 'bg-red-500';

              return (
                <div
                  key={difficulty}
                  className="bg-zinc-950 p-4 rounded-lg space-y-2.5"
                >
                  <div className="flex items-center justify-between text-xs">
                    <Badge type="difficulty" value={difficulty} />
                    <div className="flex items-center gap-1 font-mono tabular-nums text-zinc-400">
                      <span>{count}</span>
                      <span className="inline-block w-[6ch] text-right text-[10px] text-zinc-600">
                        ({percentage}%)
                      </span>
                    </div>
                  </div>
                  <div className="w-full h-1 bg-zinc-900 rounded-full overflow-hidden">
                    <div
                      className={`h-full ${barColor} rounded-full`}
                      style={{ width: `${percentage}%` }}
                    ></div>
                  </div>
                </div>
              );
            })}
          </div>
        </div>
      </div>
    </div>
  );
};
