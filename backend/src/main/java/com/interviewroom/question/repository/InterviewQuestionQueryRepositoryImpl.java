package com.interviewroom.question.repository;

import com.interviewroom.question.domain.Category;
import com.interviewroom.question.domain.Difficulty;
import com.interviewroom.question.domain.InterviewQuestion;
import com.interviewroom.question.domain.QuestionType;
import com.interviewroom.question.dto.request.QuestionSearchCondition;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.dsl.EnumPath;
import com.querydsl.core.types.dsl.Expressions;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.util.StringUtils;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static com.interviewroom.question.domain.QInterviewQuestion.interviewQuestion;

public class InterviewQuestionQueryRepositoryImpl implements InterviewQuestionQueryRepository {

    @PersistenceContext
    private EntityManager em;

    @Override
    public List<InterviewQuestion> search(QuestionSearchCondition condition) {
        return search(condition, Pageable.unpaged()).getContent();
    }

    @Override
    public Page<InterviewQuestion> search(
            QuestionSearchCondition condition, Pageable pageable) {

        JPAQueryFactory queryFactory = new JPAQueryFactory(em);
        BooleanBuilder filters = buildFilters(condition);
        boolean oldestFirst = QuestionSearchCondition.OLDEST.equals(condition.getSort());

        JPAQuery<InterviewQuestion> contentQuery = queryFactory.selectFrom(interviewQuestion)
                .where(filters)
                .orderBy(
                        oldestFirst ? interviewQuestion.createdAt.asc() : interviewQuestion.createdAt.desc(),
                        oldestFirst ? interviewQuestion.id.asc() : interviewQuestion.id.desc()
                );

        if (pageable.isUnpaged()) {
            return new PageImpl<>(contentQuery.fetch());
        }

        List<InterviewQuestion> content = contentQuery
                .offset(Math.toIntExact(pageable.getOffset()))
                .limit(pageable.getPageSize())
                .fetch();

        Long totalElements = queryFactory.select(interviewQuestion.count())
                .from(interviewQuestion)
                .where(filters)
                .fetchOne();

        return new PageImpl<>(content, pageable, totalElements);
    }

    @Override
    public Map<QuestionType, Long> countByQuestionType() {
        return countBy(interviewQuestion.questionType, QuestionType.class);
    }

    @Override
    public Map<Category, Long> countByCategory() {
        return countBy(interviewQuestion.category, Category.class);
    }

    @Override
    public Map<Difficulty, Long> countByDifficulty() {
        return countBy(interviewQuestion.difficulty, Difficulty.class);
    }

    private <E extends Enum<E>> Map<E, Long> countBy(EnumPath<E> field, Class<E> type) {
        Map<E, Long> counts = new EnumMap<>(type);
        for (E value : type.getEnumConstants()) {
            counts.put(value, 0L);
        }

        var count = interviewQuestion.id.count();
        var rows = new JPAQueryFactory(em)
                .select(field, count)
                .from(interviewQuestion)
                .groupBy(field)
                .fetch();
        for (var row : rows) {
            E value = row.get(field);
            if (value != null) {
                counts.put(value, row.get(count));
            }
        }
        return counts;
    }

    @Override
    public List<InterviewQuestion> findRecent(int limit) {
        return new JPAQueryFactory(em)
                .selectFrom(interviewQuestion)
                .orderBy(interviewQuestion.createdAt.desc(), interviewQuestion.id.desc())
                .limit(limit)
                .fetch();
    }

    private BooleanBuilder buildFilters(QuestionSearchCondition condition) {
        BooleanBuilder filters = new BooleanBuilder();

        if (StringUtils.hasText(condition.getKeyword())) {
            var pattern = Expressions.asString("%" + condition.getKeyword() + "%").lower();
            // Preserve the original LIKE wildcard and escape behavior.
            filters.and(Expressions.booleanTemplate("{0} like {1}", interviewQuestion.question.lower(), pattern)
                    .or(Expressions.booleanTemplate("{0} like {1}", interviewQuestion.answer.lower(), pattern)));
        }
        if (condition.getCategory() != null) {
            filters.and(interviewQuestion.category.eq(condition.getCategory()));
        }
        if (condition.getDifficulty() != null) {
            filters.and(interviewQuestion.difficulty.eq(condition.getDifficulty()));
        }
        if (condition.getQuestionType() != null) {
            filters.and(interviewQuestion.questionType.eq(condition.getQuestionType()));
        }
        if (condition.getFavorite() != null) {
            filters.and(interviewQuestion.favorite.eq(condition.getFavorite()));
        }
        if (condition.getReviewStatus() != null) {
            filters.and(interviewQuestion.reviewStatus.eq(condition.getReviewStatus()));
        }

        return filters;
    }
}
