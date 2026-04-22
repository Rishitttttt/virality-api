package andaz.user.repository;

import andaz.user.entity.comment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommentRepository extends JpaRepository<comment, Long> {
}
