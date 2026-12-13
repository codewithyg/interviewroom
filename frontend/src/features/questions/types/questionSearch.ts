import type { Category, Difficulty, QuestionType, ReviewStatus } from './question';

export type QuestionSort = 'latest' | 'oldest';

export type QuestionSearchCondition = {
  keyword: string;
  category: Category | '';
  difficulty: Difficulty | '';
  questionType: QuestionType | '';
  favoriteOnly: boolean;
  reviewStatus: ReviewStatus | '';
};
