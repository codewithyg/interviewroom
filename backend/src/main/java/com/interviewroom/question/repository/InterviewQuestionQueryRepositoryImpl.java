package com.interviewroom.question.repository;

import com.interviewroom.question.domain.InterviewQuestion;
import com.interviewroom.question.dto.request.QuestionSearchCondition;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InterviewQuestionQueryRepositoryImpl implements InterviewQuestionQueryRepository{

    @PersistenceContext
    private EntityManager em;

    @Override
    public List<InterviewQuestion> search(QuestionSearchCondition condition) {
        return search(condition, Pageable.unpaged()).getContent();
    }

    @Override
    public Page<InterviewQuestion> search(
            QuestionSearchCondition condition, Pageable pageable) {

        StringBuilder jpql = new StringBuilder(" from InterviewQuestion q");
        Map<String, Object> parameters = new HashMap<>();
        boolean hasWhere = false;

        if (StringUtils.hasText(condition.getKeyword())) {
            jpql.append(" where (lower(q.question) like lower(concat('%', :keyword, '%'))");
            jpql.append(" or lower(q.answer) like lower(concat('%', :keyword, '%')))");
            parameters.put("keyword", condition.getKeyword());
            hasWhere = true;
        }

        if (condition.getCategory() != null) {
            jpql.append(hasWhere ? " and" : " where");
            jpql.append(" q.category = :category");
            parameters.put("category", condition.getCategory());
            hasWhere = true;
        }

        if (condition.getDifficulty() != null) {
            jpql.append(hasWhere ? " and" : " where");
            jpql.append(" q.difficulty = :difficulty");
            parameters.put("difficulty", condition.getDifficulty());
            hasWhere = true;
        }

        if (condition.getQuestionType() != null) {
            jpql.append(hasWhere ? " and" : " where");
            jpql.append(" q.questionType = :questionType");
            parameters.put("questionType", condition.getQuestionType());
        }

        String fromAndWhere = jpql.toString();

        TypedQuery<InterviewQuestion> contentQuery = em.createQuery(
                "select q" + fromAndWhere + " order by q.createdAt desc, q.id desc",
                InterviewQuestion.class
        );
        parameters.forEach(contentQuery::setParameter);

        if (pageable.isUnpaged()) {
            return new PageImpl<>(contentQuery.getResultList());
        }

        List<InterviewQuestion> content = contentQuery
                .setFirstResult(Math.toIntExact(pageable.getOffset()))
                .setMaxResults(pageable.getPageSize())
                .getResultList();

        TypedQuery<Long> countQuery = em.createQuery(
                "select count(q)" + fromAndWhere,
                Long.class
        );
        parameters.forEach(countQuery::setParameter);

        long totalElements = countQuery.getSingleResult();
        return new PageImpl<>(content, pageable, totalElements);
    }

}
