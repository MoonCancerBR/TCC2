from pathlib import Path

from reportlab.lib import colors
from reportlab.lib.enums import TA_LEFT
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle, getSampleStyleSheet
from reportlab.lib.units import cm, mm
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.platypus import Flowable, PageBreak, Paragraph, SimpleDocTemplate, Spacer, Table, TableStyle

from generate_genogram_relations_legend_pdf import MaterialIcon, icon_path


ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "output" / "pdf"
FONT_DIR = Path("C:/Windows/Fonts")
pdfmetrics.registerFont(TTFont("Arial", str(FONT_DIR / "arial.ttf")))
pdfmetrics.registerFont(TTFont("Arial-Bold", str(FONT_DIR / "arialbd.ttf")))

INK = colors.HexColor("#17212B")
MUTED = colors.HexColor("#4B5563")
SECTION_BLUE = colors.HexColor("#EAF3FB")
SECTION_INK = colors.HexColor("#24577A")
BORDER = colors.HexColor("#D6DEE5")
WHITE = colors.white


class IconSample(Flowable):
    def __init__(self, name, size=9 * mm):
        super().__init__()
        self.path = icon_path(name)
        self.width = self.height = size

    def draw(self):
        icon = MaterialIcon(self.path, size=self.width)
        icon.canv = self.canv
        icon.draw()


class NetworkBubbleSample(Flowable):
    def __init__(self, icon_name="FamilyRestroom", width=27 * mm, height=10 * mm):
        super().__init__()
        self.path = icon_path(icon_name)
        self.width, self.height = width, height

    def draw(self):
        c = self.canv
        c.saveState()
        x, y = self.width / 2, self.height / 2
        c.setStrokeColor(colors.black)
        c.setLineWidth(1.1)
        c.circle(x, y, 3.7 * mm, stroke=1, fill=0)
        icon_size = 4.6 * mm
        c.translate(x - icon_size / 2, y - icon_size / 2)
        icon = MaterialIcon(self.path, size=icon_size)
        icon.canv = c
        icon.draw()
        c.restoreState()


class ShapeSample(Flowable):
    def __init__(self, kind, width=27 * mm, height=8.5 * mm):
        super().__init__()
        self.kind, self.width, self.height = kind, width, height

    def draw(self):
        c = self.canv
        w, h = self.width, self.height
        x, y = w / 2, h / 2
        c.saveState()
        c.setLineCap(1)
        if self.kind in {"square", "circle", "diamond", "ego", "name_year", "death", "years"}:
            r = 2.4 * mm
            c.setStrokeColor(colors.black)
            c.setLineWidth(1.1)
            if self.kind == "square":
                c.rect(x-r, y-r, 2*r, 2*r, stroke=1, fill=0)
            elif self.kind == "circle":
                c.circle(x, y, r, stroke=1, fill=0)
            elif self.kind == "diamond":
                p=c.beginPath(); p.moveTo(x,y+r); p.lineTo(x+r,y); p.lineTo(x,y-r); p.lineTo(x-r,y); p.close()
                c.drawPath(p, stroke=1, fill=0)
            elif self.kind == "ego":
                c.rect(x-r, y-r, 2*r, 2*r, stroke=1, fill=0)
                c.setLineWidth(.55); c.rect(x-r+1*mm,y-r+1*mm,2*r-2*mm,2*r-2*mm,stroke=1,fill=0)
            elif self.kind in {"name_year", "years"}:
                c.rect(x-r, y+1.8*mm, 2*r, 2*r, stroke=1, fill=0)
                c.setFillColor(INK); c.setFont("Arial", 5.5)
                c.drawCentredString(x, y-1.1*mm, "Nome")
                c.drawCentredString(x, y-3.1*mm, "2000")
            else:
                c.circle(x, y, r, stroke=1, fill=0)
                c.setStrokeColor(colors.HexColor("#D32F2F")); c.setLineWidth(1.25)
                c.line(x-r, y-r, x+r, y+r); c.line(x-r, y+r, x+r, y-r)
        elif self.kind.startswith("gen_"):
            c.setLineWidth(1.35)
            color = colors.black
            c.setStrokeColor(color)
            if self.kind == "gen_union_gray": c.setStrokeColor(colors.HexColor("#616161"))
            if self.kind == "gen_union_dashed": c.setDash(4, 3)
            if self.kind in {"gen_filiation_adopt", "gen_filiation_create"}:
                c.setStrokeColor(colors.blue if self.kind.endswith("adopt") else colors.HexColor("#424242"))
                c.setDash(3, 3) if self.kind.endswith("adopt") else c.setDash(1, 3)
            if self.kind.startswith("gen_filiation"):
                c.line(x-7*mm, h-1*mm, x-7*mm, y)
                c.line(x-7*mm, y, x+7*mm, y)
                c.line(x+7*mm, y, x+7*mm, 1*mm)
            else:
                c.line(2*mm, y, w-2*mm, y)
                if self.kind in {"gen_union_separated", "gen_union_divorced"}:
                    c.setDash(); c.setStrokeColor(colors.HexColor("#D32F2F")); c.setLineWidth(1.5)
                    c.line(x-1*mm, y-2.5*mm, x+2*mm, y+2.5*mm)
                    if self.kind == "gen_union_divorced":
                        c.line(x-4*mm, y-2.5*mm, x-1*mm, y+2.5*mm)
        elif self.kind.startswith("emotion_"):
            c.setLineWidth(1.35)
            green=colors.HexColor("#2E7D32"); red=colors.HexColor("#D32F2F")
            if self.kind == "emotion_near":
                c.setStrokeColor(green); count=1
            elif self.kind == "emotion_close":
                c.setStrokeColor(green); count=2
            elif self.kind == "emotion_conflict":
                c.setStrokeColor(red); p=c.beginPath(); p.moveTo(2*mm,y)
                for i in range(1,13): p.lineTo(2*mm+(w-4*mm)*i/12,y+(2*mm if i%2 else -2*mm))
                c.drawPath(p,stroke=1,fill=0); count=0
            elif self.kind == "emotion_broken":
                c.setStrokeColor(red); count=1
            else:
                c.setStrokeColor(colors.HexColor("#777777")); c.setDash(3,2); count=1
            for i in range(count):
                yy=2*mm+i*1.6*mm; p=c.beginPath(); p.moveTo(2*mm,yy)
                p.curveTo(w*.28,yy+4*mm,w*.72,yy+4*mm,w-2*mm,yy); c.drawPath(p,stroke=1,fill=0)
            if self.kind == "emotion_broken":
                c.setDash(); c.setStrokeColor(red); c.line(x-2*mm,y-2.5*mm,x-2*mm,y+2.5*mm); c.line(x+2*mm,y-2.5*mm,x+2*mm,y+2.5*mm)
        elif self.kind.startswith("eco_"):
            c.setLineCap(1)
            if self.kind.startswith("eco_line_"):
                color, width, dash = {
                    "eco_line_strong": (colors.HexColor("#1A1A1A"), 3.2, None),
                    "eco_line_weak": (colors.HexColor("#555555"), .9, None),
                    "eco_line_conflict": (colors.HexColor("#CC0000"), 2.5, (4,3)),
                    "eco_line_compensatory": (colors.HexColor("#FF8C00"), 1.7, (1,3)),
                    "eco_line_neutral": (colors.HexColor("#999999"), 1.4, None),
                }[self.kind]
                c.setStrokeColor(color); c.setLineWidth(width)
                if dash: c.setDash(*dash)
                c.line(2*mm,y,w-2*mm,y)
            elif self.kind.startswith("eco_arrow"):
                c.setStrokeColor(colors.HexColor("#333333")); c.setFillColor(colors.HexColor("#333333")); c.setLineWidth(1.2)
                c.line(4*mm,y,w-4*mm,y)
                ends = {"eco_arrow_to_patient": (4*mm,), "eco_arrow_to_network": (w-4*mm,), "eco_arrow_mutual": (4*mm,w-4*mm)}[self.kind]
                for tip in ends:
                    direction=1 if tip==4*mm else -1
                    p=c.beginPath(); p.moveTo(tip,y); p.lineTo(tip+direction*3*mm,y+2*mm); p.lineTo(tip+direction*3*mm,y-2*mm); p.close(); c.drawPath(p,stroke=0,fill=1)
            elif self.kind == "eco_stress":
                c.setStrokeColor(colors.HexColor("#333333")); c.setLineWidth(1.3); c.line(2*mm,y,w-2*mm,y)
                c.setFillColor(colors.red); c.setStrokeColor(colors.red); c.circle(x,y,2*mm,stroke=1,fill=1)
        c.restoreState()


def build_styles():
    styles=getSampleStyleSheet()
    return {
        "title": ParagraphStyle("DocTitle",parent=styles["Title"],fontName="Arial-Bold",fontSize=18,leading=22,textColor=INK,alignment=TA_LEFT,spaceAfter=4),
        "subtitle": ParagraphStyle("DocSub",parent=styles["BodyText"],fontName="Arial",fontSize=9,leading=12,textColor=MUTED,spaceAfter=9),
        "head": ParagraphStyle("TableHead",parent=styles["BodyText"],fontName="Arial-Bold",fontSize=8.5,leading=10,textColor=INK),
        "body": ParagraphStyle("TableBody",parent=styles["BodyText"],fontName="Arial",fontSize=8.2,leading=10,textColor=INK),
        "bold": ParagraphStyle("TableBold",parent=styles["BodyText"],fontName="Arial-Bold",fontSize=8.2,leading=10,textColor=INK),
        "section": ParagraphStyle("SectionHead",parent=styles["BodyText"],fontName="Arial-Bold",fontSize=9,leading=11,textColor=SECTION_INK),
    }


def section_table(name, items, styles):
    rows=[[Paragraph(name,styles["section"]),"", ""],
          [Paragraph("Ícone",styles["head"]),Paragraph("Descrição do símbolo",styles["head"]),Paragraph("O que representa",styles["head"])]]
    for sample, description, meaning in items:
        rows.append([sample,Paragraph(description,styles["bold"]),Paragraph(meaning,styles["body"])])
    table=Table(rows,colWidths=[29*mm,49*mm,94*mm],repeatRows=2,hAlign="LEFT")
    table.setStyle(TableStyle([
        ("SPAN",(0,0),(-1,0)),("BACKGROUND",(0,0),(-1,0),SECTION_BLUE),
        ("BACKGROUND",(0,1),(-1,-1),WHITE),
        ("BOX",(0,0),(-1,-1),.55,BORDER),("INNERGRID",(0,1),(-1,-1),.35,BORDER),
        ("LINEBELOW",(0,1),(-1,1),.8,BORDER),("VALIGN",(0,0),(-1,-1),"MIDDLE"),
        ("ALIGN",(0,0),(0,-1),"CENTER"),
        ("LEFTPADDING",(0,0),(-1,-1),6),("RIGHTPADDING",(0,0),(-1,-1),6),
        ("TOPPADDING",(0,0),(-1,-1),2.5),("BOTTOMPADDING",(0,0),(-1,-1),2.5),
    ]))
    return table


def build_document(path, title_text, subtitle_text, page_sections):
    styles=build_styles()
    doc=SimpleDocTemplate(str(path),pagesize=A4,rightMargin=2*cm,leftMargin=2*cm,topMargin=1.45*cm,bottomMargin=1.45*cm,title=title_text,author="GenoMap")
    story=[]
    for page_index, sections in enumerate(page_sections):
        if page_index: story.append(PageBreak())
        story.extend([Paragraph(title_text,styles["title"]),Paragraph(subtitle_text,styles["subtitle"])])
        for part_name, items in sections:
            story.append(section_table(part_name,items,styles))
            story.append(Spacer(1,3.5*mm))
    doc.build(story)


def create_ecomapa():
    p1=[("Parte 1 - Categorias de redes",[
        (IconSample("FamilyRestroom"),"Ícone de família","familiares, cuidadores próximos e vínculos domésticos."),
        (IconSample("Work"),"Ícone de trabalho","emprego, colegas, chefias e relações ocupacionais."),
        (IconSample("Church"),"Ícone religioso","igreja, grupos espirituais, lideranças e práticas de fé."),
        (IconSample("Groups"),"Ícone de comunidade","vizinhança, grupos sociais, escola, lazer e território."),
        (IconSample("LocalHospital"),"Ícone de saúde","serviços, profissionais, unidades de saúde e rede terapêutica."),
        (IconSample("Person"),"Ícone de pessoa","apoios que não se encaixam nas categorias anteriores."),
        (NetworkBubbleSample(),"Bolha com fundo branco, contorno e ícone pretos","as bolhas usam fundo branco, contorno preto e ícone preto. A categoria é indicada pelo ícone e pelo nome da rede."),
    ])]
    p2=[("Parte 2 - Legenda de vínculos",[
        (ShapeSample("eco_line_strong"),"Linha preta grossa","relação forte, frequente ou muito significativa para o cuidado."),
        (ShapeSample("eco_line_weak"),"Linha cinza fina","relação fraca, pouco frequente ou com baixa disponibilidade."),
        (ShapeSample("eco_line_conflict"),"Linha vermelha tracejada","relação conflituosa, marcada por tensão, desgaste ou ambivalência."),
        (ShapeSample("eco_line_compensatory"),"Linha laranja pontilhada","relação compensatória, acionada como suporte em momentos específicos."),
        (ShapeSample("eco_line_neutral"),"Linha cinza","relação neutra ou ainda sem qualificação clínica definida."),
        (ShapeSample("eco_arrow_to_patient"),"Seta para o paciente","a rede oferece ou entrega apoio ao paciente."),
        (ShapeSample("eco_arrow_to_network"),"Seta para a rede","o paciente oferece apoio, cuidado ou recursos para aquela rede."),
        (ShapeSample("eco_arrow_mutual"),"Setas nos dois sentidos","há troca mútua de apoio entre paciente e rede."),
        (ShapeSample("eco_stress"),"Marcador vermelho no traço","indica que o vínculo pode gerar estresse ao paciente."),
        (NetworkBubbleSample(),"Tamanho dos nós","paciente e redes mantêm tamanho fixo para facilitar leitura e arraste."),
    ])]
    build_document(OUT/"tabela_legenda_ecomapa.pdf","Legenda do Ecomapa","Categorias de redes de apoio, tipos de vínculo, direção do apoio e marcadores conforme o aplicativo.",[p1,p2])


def create_genograma():
    people=[
        (ShapeSample("square"),"Quadrado","pessoa identificada como masculina."),
        (ShapeSample("circle"),"Círculo","pessoa identificada como feminina."),
        (ShapeSample("diamond"),"Losango","pessoa não-binária, outro gênero ou gênero não informado."),
        (ShapeSample("ego"),"Símbolo duplo","paciente central do genograma, também chamado de ego."),
        (ShapeSample("name_year"),"Nome e ano abaixo","identificação do membro e referência de nascimento ou ciclo de vida."),
        (ShapeSample("death"),"X sobre o símbolo","indica pessoa falecida."),
        (ShapeSample("years"),"Anos abaixo do nome","quando disponível, mostra nascimento e falecimento."),
    ]
    links=[
        (ShapeSample("gen_union_black"),"Linha contínua preta","casamento formal entre dois membros."),
        (ShapeSample("gen_union_gray"),"Linha contínua cinza","união registrada sem marca de casamento formal."),
        (ShapeSample("gen_union_dashed"),"Linha tracejada","união estável, namoro ou vínculo conjugal menos formalizado."),
        (ShapeSample("gen_union_separated"),"Um traço vermelho","separação do casal."),
        (ShapeSample("gen_union_divorced"),"Dois traços vermelhos","divórcio."),
        (ShapeSample("gen_filiation_bio"),"Linha contínua preta","filiação biológica."),
        (ShapeSample("gen_filiation_adopt"),"Linha tracejada azul","filiação adotiva."),
        (ShapeSample("gen_filiation_create"),"Linha pontilhada cinza-escura","vínculo de cuidado ou criação sem filiação biológica ou adotiva."),
        (ShapeSample("gen_filiation_bio"),"Conexão descendente","liga pais ou responsáveis ao filho representado em geração abaixo."),
    ]
    emotion=[
        (ShapeSample("emotion_near"),"Linha verde curva","proximidade emocional."),
        (ShapeSample("emotion_close"),"Duas ou três curvas verdes","vínculo muito próximo, intenso ou fundido."),
        (ShapeSample("emotion_conflict"),"Ziguezague vermelho","relação conflituosa."),
        (ShapeSample("emotion_broken"),"Linha cortada","vínculo rompido."),
        (ShapeSample("emotion_distant"),"Linha cinza tracejada","relação distante."),
    ]
    icons=[
        ("Favorite","Ativo","Coração preenchido","casamento, namoro ou união em andamento."),
        ("SyncDisabled","Separado","Setas circulares riscadas","relação conjugal encerrada por separação."),
        ("HeartBroken","Divorciado","Coração partido","relação conjugal encerrada por divórcio."),
        ("FamilyRestroom","Biológico","Grupo de pessoas / família","vínculo de filiação biológica."),
        ("VolunteerActivism","Adotivo","Mão oferecendo um coração","vínculo de adoção."),
        ("Home","Criação","Casa","vínculo de cuidado ou criação sem filiação biológica."),
        ("Favorite","Muito próximo","Coração preenchido","vínculo emocional muito intenso."),
        ("FavoriteBorder","Próximo","Coração contornado","vínculo emocional positivo ou de proximidade."),
        ("SocialDistance","Distante","Duas pessoas afastadas","relação com pouco contato ou baixa proximidade."),
        ("Warning","Conflituoso","Triângulo de alerta","relação marcada por conflito."),
        ("HeartBroken","Rompido","Coração partido","vínculo emocional interrompido."),
    ]
    icon_items=[(IconSample(icon),symbol,meaning) for icon,label,symbol,meaning in icons]
    sections=[
        [("Parte 1 - Representação das pessoas",people),("Parte 2 - Representações de vínculos e filiações",links)],
        [("Parte 3 - Laços emocionais",emotion),("Parte 4 - Ícones de uniões, filiações e afinidades",icon_items)],
    ]
    build_document(OUT/"tabela_legenda_genograma.pdf","Legenda do Genograma","Representações das pessoas, vínculos, filiações, laços emocionais e ícones das listas conforme o aplicativo.",sections)


if __name__ == "__main__":
    create_ecomapa()
    create_genograma()
    print(OUT/"tabela_legenda_ecomapa.pdf")
    print(OUT/"tabela_legenda_genograma.pdf")
