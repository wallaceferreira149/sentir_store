import { Link } from '@tanstack/react-router'
import { ArrowLeft, Shirt } from 'lucide-react'

export function PrivacidadePage() {
  return (
    <div className="min-h-screen bg-background">
      <header className="border-b border-border bg-card">
        <div className="mx-auto flex h-16 max-w-3xl items-center justify-between px-4">
          <Link to="/" className="flex items-center gap-2 font-semibold tracking-tight">
            <Shirt className="h-5 w-5 text-primary" />
            Renata Store
          </Link>
          <Link to="/" className="inline-flex items-center gap-1 text-sm text-muted-foreground hover:text-foreground">
            <ArrowLeft className="h-4 w-4" />
            Voltar
          </Link>
        </div>
      </header>

      <main className="mx-auto max-w-3xl space-y-8 px-4 py-10">
        <div className="space-y-2">
          <h1 className="text-3xl font-semibold tracking-tight">Política de Privacidade</h1>
          <p className="text-sm text-muted-foreground">Última atualização: novembro de 2026.</p>
        </div>

        <section className="space-y-2">
          <h2 className="text-xl font-semibold">1. Quem trata seus dados</h2>
          <p className="text-muted-foreground">
            A Renata Store, inscrita no CNPJ da loja, com atendimento em Brasília/DF, é a controladora
            dos dados pessoais coletados neste site e no atendimento por WhatsApp. Dúvidas e pedidos
            podem ser feitos pelo mesmo canal de WhatsApp usado no atendimento.
          </p>
        </section>

        <section className="space-y-2">
          <h2 className="text-xl font-semibold">2. Quais dados coletamos</h2>
          <ul className="list-disc space-y-1 pl-5 text-muted-foreground">
            <li>Nome, telefone (WhatsApp) e, opcionalmente, cidade.</li>
            <li>Endereço de entrega, quando você faz um pedido.</li>
            <li>Peças escolhidas, tamanhos, cores e quantidades.</li>
            <li>Registros de pagamento e entrega necessários para a venda.</li>
            <li>Data, hora e texto do consentimento dado neste site.</li>
          </ul>
          <p className="text-muted-foreground">
            Não coletamos CPF, dados de cartão ou senhas de banco. Não usamos cookies de publicidade
            nem rastreadores de terceiros.
          </p>
        </section>

        <section className="space-y-2">
          <h2 className="text-xl font-semibold">3. Para que usamos</h2>
          <ul className="list-disc space-y-1 pl-5 text-muted-foreground">
            <li>Enviar catálogos e responder contatos, com base no seu consentimento.</li>
            <li>Registrar pedidos, confirmar estoque, cobrar e entregar, com base na execução do contrato.</li>
            <li>Cumprir obrigações fiscais e financeiras, com base em obrigação legal.</li>
            <li>Prevenir fraudes e manter a segurança do atendimento.</li>
          </ul>
        </section>

        <section className="space-y-2">
          <h2 className="text-xl font-semibold">4. Com quem compartilhamos</h2>
          <p className="text-muted-foreground">
            Compartilhamos com a fábrica apenas o necessário para produzir e enviar o pedido: peças,
            tamanhos, cores e quantidades. O representante recebe a lista agregada, sem seus dados
            pessoais. Serviços de hospedagem e armazenamento de arquivos tratam dados em nosso nome,
            com contrato e medidas de segurança.
          </p>
        </section>

        <section className="space-y-2">
          <h2 className="text-xl font-semibold">5. Por quanto tempo guardamos</h2>
          <p className="text-muted-foreground">
            Dados de contato e preferências ficam enquanto houver relacionamento ou até você pedir a
            exclusão. Registros fiscais e financeiros são mantidos por 5 anos, conforme a legislação.
            Depois desse prazo, são eliminados ou anonimizados.
          </p>
        </section>

        <section className="space-y-2">
          <h2 className="text-xl font-semibold">6. Seus direitos</h2>
          <p className="text-muted-foreground">
            Você pode pedir confirmação de tratamento, acesso, correção, anonimização, portabilidade,
            eliminação de dados desnecessários e revogação do consentimento. Para exercer, fale com a
            loja pelo WhatsApp de atendimento. Respondemos em até 15 dias.
          </p>
        </section>

        <section className="space-y-2">
          <h2 className="text-xl font-semibold">7. Segurança</h2>
          <p className="text-muted-foreground">
            O acesso ao catálogo é feito por link e código pessoal. Senhas da equipe são armazenadas
            com criptografia forte, o acesso é registrado e os dados trafegam por conexão segura.
            Em caso de incidente relevante, comunicamos as pessoas afetadas e a ANPD.
          </p>
        </section>

        <section className="space-y-2">
          <h2 className="text-xl font-semibold">8. Cookies</h2>
          <p className="text-muted-foreground">
            Usamos apenas um cookie essencial para manter sua sessão aberta no catálogo por até 30
            dias. Ele não é usado para publicidade e pode ser apagado ao sair do catálogo.
          </p>
        </section>

        <div className="rounded-xl border border-border bg-card p-6 text-sm text-muted-foreground">
          Ao enviar o formulário da página inicial, você concorda com esta política e autoriza o
          contato pelo WhatsApp. Você pode revogar o consentimento a qualquer momento.
        </div>
      </main>
    </div>
  )
}
