import React, { useState, useEffect, useCallback } from 'react';
import { BrowserRouter, Routes, Route } from 'react-router-dom';
import type { InterviewQuestionListItem } from '../features/questions/types/question';
import { getQuestions } from '../features/questions/api/questionApi';
import { getUserErrorMessage } from '../lib/api';
import { AppLayout } from '../components/layout/AppLayout';
import { NotFoundPage } from '../components/NotFoundPage';
import { DashboardPage } from '../features/questions/pages/DashboardPage';
import { QuestionListPage } from '../features/questions/pages/QuestionListPage';
import { QuestionDetailPage } from '../features/questions/pages/QuestionDetailPage';
import { QuestionCreatePage } from '../features/questions/pages/QuestionCreatePage';
import { QuestionEditPage } from '../features/questions/pages/QuestionEditPage';
import { LearningMaterialListPage } from '../features/learning-materials/pages/LearningMaterialListPage';
import { LearningMaterialCreatePage } from '../features/learning-materials/pages/LearningMaterialCreatePage';
import { LearningMaterialDetailPage } from '../features/learning-materials/pages/LearningMaterialDetailPage';
import { LearningMaterialEditPage } from '../features/learning-materials/pages/LearningMaterialEditPage';

export interface QuestionsContextType {
  questions: InterviewQuestionListItem[];
  isLoading: boolean;
  error: Error | null;
  refreshQuestions: () => Promise<void>;
}

const App: React.FC = () => {
  const [questions, setQuestions] = useState<InterviewQuestionListItem[]>([]);
  const [isLoading, setIsLoading] = useState<boolean>(true);
  const [error, setError] = useState<Error | null>(null);

  const refreshQuestions = useCallback(async () => {
    setIsLoading(true);
    setError(null);
    try {
      const data = await getQuestions();
      setQuestions(data);
    } catch (err) {
      setError(
        err instanceof Error
          ? new Error(getUserErrorMessage(err, '질문 목록을 불러오는 중 오류가 발생했습니다.'))
          : new Error('질문 목록을 불러오는 중 오류가 발생했습니다.')
      );
    } finally {
      setIsLoading(false);
    }
  }, []);

  useEffect(() => {
    refreshQuestions();
  }, [refreshQuestions]);

  return (
    <BrowserRouter>
      <Routes>
        {/* Main layout wrapper */}
        <Route
          element={
            <AppLayout
              questionsCount={questions.length}
              questions={questions}
              isLoading={isLoading}
              error={error}
              refreshQuestions={refreshQuestions}
            />
          }
        >
          {/* Dashboard route */}
          <Route
            path="/"
            element={<DashboardPage />}
          />
          {/* Question List route */}
          <Route
            path="/questions"
            element={<QuestionListPage />}
          />
          {/* Question Create route */}
          <Route
            path="/questions/new"
            element={<QuestionCreatePage />}
          />
          {/* Question Detail route */}
          <Route
            path="/questions/:id"
            element={<QuestionDetailPage />}
          />
          {/* Question Edit route */}
          <Route
            path="/questions/:id/edit"
            element={<QuestionEditPage />}
          />
          {/* Learning Material List route */}
          <Route
            path="/learning-materials"
            element={<LearningMaterialListPage />}
          />
          {/* Learning Material Create route */}
          <Route
            path="/learning-materials/new"
            element={<LearningMaterialCreatePage />}
          />
          {/* Learning Material Detail route */}
          <Route
            path="/learning-materials/:id"
            element={<LearningMaterialDetailPage />}
          />
          {/* Learning Material Edit route */}
          <Route
            path="/learning-materials/:id/edit"
            element={<LearningMaterialEditPage />}
          />
          {/* Common 404 Not Found route */}
          <Route
            path="*"
            element={<NotFoundPage />}
          />
        </Route>
      </Routes>
    </BrowserRouter>
  );
};

export default App;

