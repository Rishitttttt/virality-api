package andaz.user.repository;

import andaz.user.entity.bot;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BotRepository extends JpaRepository<bot, Long> {
}
