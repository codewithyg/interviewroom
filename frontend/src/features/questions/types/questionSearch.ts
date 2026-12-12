import type { Category, Difficulty, QuestionType } from './question';

export type QuestionSort = 'latest' | 'oldest';

export type QuestionSearchCondition = {
  keyword: string;
  category: Category | '';
  difficulty: Difficulty | '';
  questionType: QuestionType | '';
};
