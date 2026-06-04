package com.r304.carrental.repository;

import com.r304.carrental.domain.dto.NoticeItemView;
import com.r304.carrental.domain.dto.NoticeSaveRequest;
import java.util.List;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AeNoticeRepository {

    private final JdbcTemplate jdbcTemplate;

    public AeNoticeRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<NoticeItemView> findLatestActive(Integer limit) {
        return jdbcTemplate.query(
                """
                select id, title, content, status, sort_no, publish_time
                  from ae_notice
                 where status = '1'
                 order by publish_time desc, id desc, sort_no asc
                 limit ?
                """,
                BeanPropertyRowMapper.newInstance(NoticeItemView.class),
                limit
        );
    }

    public List<NoticeItemView> findAllForAdmin() {
        return jdbcTemplate.query(
                """
                select id, title, content, status, sort_no, publish_time
                  from ae_notice
                 order by publish_time desc, id desc, sort_no asc
                """,
                BeanPropertyRowMapper.newInstance(NoticeItemView.class)
        );
    }

    public void insertNotice(NoticeSaveRequest request) {
        jdbcTemplate.update(
                """
                insert into ae_notice(title, content, status, sort_no, publish_time, create_time, update_time)
                values (?, ?, ?, ?, now(), now(), now())
                """,
                request.title(), request.content(), request.status(), request.sortNo()
        );
    }

    public void updateNotice(NoticeSaveRequest request) {
        jdbcTemplate.update(
                """
                update ae_notice
                   set title = ?, content = ?, status = ?, sort_no = ?, update_time = now()
                 where id = ?
                """,
                request.title(), request.content(), request.status(), request.sortNo(), request.id()
        );
    }

    public void updateNoticeStatus(Long noticeId, String status) {
        jdbcTemplate.update(
                "update ae_notice set status = ?, update_time = now() where id = ?",
                status, noticeId
        );
    }
}
