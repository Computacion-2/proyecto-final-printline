package com.icesi.activity.repository;

import com.icesi.activity.model.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    List<Message> findBySenderIdOrderBySendDateDesc(Long senderId);

    List<Message> findByReceiverIdOrderBySendDateDesc(Long receiverId);

    List<Message> findBySenderIdAndReceiverIdOrderBySendDateDesc(Long senderId, Long receiverId);

    List<Message> findByParentMessageId(Long parentMessageId);

    long countByReceiverIdAndReadFlagFalse(Long receiverId);

    /**
     * NO se puede usar Query Method porque:
     * 1. Requiere una condición OR entre dos combinaciones diferentes de campos:
     *    - (sender.id = u1 AND receiver.id = u2)
     *    - (sender.id = u2 AND receiver.id = u1)
     * 2. Los Query Methods solo soportan OR sobre el MISMO campo, no sobre
     *    combinaciones diferentes de campos.
     * 3. Ejemplo de lo que NO funciona: findBySenderIdAndReceiverIdOrSenderIdAndReceiverId
     *    (Spring Data JPA no puede interpretar esta estructura compleja)
     *
     * SOL: Usar @Query con JPQL
     */
    @Query("SELECT m FROM Message m WHERE " +
            "(m.sender.id = :u1 AND m.receiver.id = :u2) OR " +
            "(m.sender.id = :u2 AND m.receiver.id = :u1) " +
            "ORDER BY m.sendDate ASC")
    List<Message> findConversation(@Param("u1") Long userId1, @Param("u2") Long userId2);

    /**
     * NO se puede usar Query Method porque:
     * 1. Requiere una sentencia CASE WHEN para determinar qué ID extraer:
     *    - Si el usuario es el sender → devolver receiver.id
     *    - Si el usuario es el receiver → devolver sender.id
     * 2. Los Query Methods NO soportan lógica condicional CASE WHEN
     * 3. Requiere DISTINCT sobre un campo calculado dinámicamente
     * 4. Ejemplo de lo que NO funciona: findDistinctBySenderIdOrReceiverId
     *    (esto solo devolvería mensajes, no los IDs de los contactos)
     *
     * SOL: Usar @Query con JPQL y CASE WHEN
     */
    @Query("SELECT DISTINCT CASE WHEN m.sender.id = :userId THEN m.receiver.id ELSE m.sender.id END " +
            "FROM Message m WHERE m.sender.id = :userId OR m.receiver.id = :userId")
    List<Long> findContactIds(@Param("userId") Long userId);
}