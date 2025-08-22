package br.com.board.service;

import br.com.board.util.ConnectionFactory;

import java.sql.*;
import java.util.*;

public class RelatorioService {
    // Relatório 1: tempo por coluna e total até conclusão (cards que chegaram na FINAL)
    public java.util.List<String> relatorioTempoConclusaoPorCard(int boardId) {
        String sql = """
            SELECT c.id AS card_id, c.titulo,
                   SUM(TIMESTAMPDIFF(SECOND, m.data_entrada, COALESCE(m.data_saida, NOW()))) AS total_segundos,
                   GROUP_CONCAT(CONCAT(col.nome, ':', TIMESTAMPDIFF(SECOND, m.data_entrada, COALESCE(m.data_saida, NOW()))) ORDER BY m.id SEPARATOR ' | ') AS por_coluna
            FROM card c
            JOIN coluna colAtual ON colAtual.id = c.coluna_id
            JOIN movimentacao m ON m.card_id = c.id
            JOIN coluna col ON col.id = m.coluna_destino_id
            WHERE col.board_id = ?
            GROUP BY c.id, c.titulo
            HAVING MAX(CASE WHEN colAtual.tipo='FINAL' THEN 1 ELSE 0 END) = 1
            ORDER BY c.id;
        """;
        try (Connection conn = ConnectionFactory.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, boardId);
            try (ResultSet rs = ps.executeQuery()) {
                java.util.List<String> linhas = new java.util.ArrayList<>();
                while (rs.next()) {
                    int id = rs.getInt("card_id");
                    String titulo = rs.getString("titulo");
                    long tot = rs.getLong("total_segundos");
                    String porColuna = rs.getString("por_coluna");
                    linhas.add(String.format("Card %d - %s | Total(s): %d | %s", id, titulo, tot, porColuna));
                }
                return linhas;
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }

    // Relatório 2: bloqueios com duração
    public java.util.List<String> relatorioBloqueios(int boardId) {
        String sql = """
            SELECT c.id AS card_id, c.titulo,
                   be1.data_evento AS bloqueado_em, be1.motivo AS motivo_bloqueio,
                   be2.data_evento AS desbloqueado_em, be2.motivo AS motivo_desbloqueio,
                   TIMESTAMPDIFF(SECOND, be1.data_evento, be2.data_evento) AS segundos_bloqueado
            FROM card c
            JOIN coluna col ON col.id = c.coluna_id
            JOIN (
                 SELECT card_id, data_evento, motivo, id,
                        ROW_NUMBER() OVER (PARTITION BY card_id ORDER BY data_evento) AS rn
                 FROM bloqueio_evento WHERE tipo='BLOQUEIO'
            ) be1 ON be1.card_id = c.id
            LEFT JOIN (
                 SELECT card_id, data_evento, motivo, id,
                        ROW_NUMBER() OVER (PARTITION BY card_id ORDER BY data_evento) AS rn
                 FROM bloqueio_evento WHERE tipo='DESBLOQUEIO'
            ) be2 ON be2.card_id = be1.card_id AND be2.rn = be1.rn
            WHERE col.board_id = ?
            ORDER BY c.id, be1.data_evento;
        """;
        try (Connection conn = ConnectionFactory.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, boardId);
            try (ResultSet rs = ps.executeQuery()) {
                java.util.List<String> linhas = new java.util.ArrayList<>();
                while (rs.next()) {
                    linhas.add(String.format(
                        "Card %d - %s | Bloqueado: %s (%s) | Desbloqueado: %s (%s) | Segundos: %s",
                        rs.getInt("card_id"), rs.getString("titulo"),
                        rs.getTimestamp("bloqueado_em"), rs.getString("motivo_bloqueio"),
                        rs.getTimestamp("desbloqueado_em"), rs.getString("motivo_desbloqueio"),
                        String.valueOf(rs.getObject("segundos_bloqueado"))
                    ));
                }
                return linhas;
            }
        } catch (SQLException e) { throw new RuntimeException(e); }
    }
}
