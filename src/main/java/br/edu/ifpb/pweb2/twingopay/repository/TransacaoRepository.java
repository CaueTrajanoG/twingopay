
package br.edu.ifpb.pweb2.twingopay.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.edu.ifpb.pweb2.twingopay.enuns.Movimento;
import br.edu.ifpb.pweb2.twingopay.model.Transacao;

public interface TransacaoRepository extends JpaRepository<Transacao, Integer> {

    List<Transacao> findByConta_Correntista_IdAndDataBetween(
            Integer correntistaId, LocalDate inicio, LocalDate fim);

    Page<Transacao> findByConta_IdAndDataBetween(
            Integer contaId, LocalDate inicio, LocalDate fim, Pageable pageable);

    @Query("""
            SELECT COALESCE(SUM(
                CASE WHEN t.movimento = :debito
                THEN -t.valor ELSE t.valor END
            ), 0)
            FROM Transacao t
            WHERE t.conta.id = :contaId
            AND t.data BETWEEN :inicio AND :fim
            """)
    BigDecimal calcularSaldoPeriodo(
            @Param("contaId") Integer contaId,
            @Param("inicio") LocalDate inicio,
            @Param("fim") LocalDate fim,
            @Param("debito") Movimento debito);
}
