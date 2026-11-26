interface PaginacaoProps {
  paginaAtual: number;
  totalPaginas: number;
  onMudarPagina: (page: number) => void;
}

export function Paginacao({ paginaAtual, totalPaginas, onMudarPagina }: PaginacaoProps) {
  if (totalPaginas <= 1) return null;

  const paginas: number[] = [];
  const inicio = Math.max(0, paginaAtual - 2);
  const fim = Math.min(totalPaginas - 1, paginaAtual + 2);

  for (let i = inicio; i <= fim; i++) {
    paginas.push(i);
  }

  return (
    <div className="pagination">
      <button disabled={paginaAtual === 0} onClick={() => onMudarPagina(paginaAtual - 1)}>
        ← Anterior
      </button>
      {paginas.map((p) => (
        <button key={p} className={p === paginaAtual ? 'active' : ''} onClick={() => onMudarPagina(p)}>
          {p + 1}
        </button>
      ))}
      <button disabled={paginaAtual >= totalPaginas - 1} onClick={() => onMudarPagina(paginaAtual + 1)}>
        Próxima →
      </button>
    </div>
  );
}
