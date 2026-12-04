from pathlib import Path

from reportlab.lib import colors
from reportlab.lib.enums import TA_LEFT
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle, getSampleStyleSheet
from reportlab.lib.units import cm, mm
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.platypus import Flowable, PageBreak, Paragraph, SimpleDocTemplate, Spacer, Table, TableStyle

from generate_ecomapa_icons_pdf import MaterialIcon as BaseMaterialIcon


ROOT = Path(__file__).resolve().parents[1]
OUTPUT = ROOT / "output" / "pdf" / "legenda_icones_relacoes_genograma.pdf"
FONT_DIR = Path("C:/Windows/Fonts")
pdfmetrics.registerFont(TTFont("Arial", str(FONT_DIR / "arial.ttf")))
pdfmetrics.registerFont(TTFont("Arial-Bold", str(FONT_DIR / "arialbd.ttf")))

INK = colors.HexColor("#111827")
MUTED = colors.HexColor("#4B5563")
ACCENT = colors.HexColor("#1F6B65")
LIGHT = colors.HexColor("#F3F7F6")
BORDER = colors.HexColor("#D7E1DF")


def icon_path(name):
    """Read the exact filled Compose Material vector from the Gradle source archive."""
    import re
    import zipfile

    cache = Path.home() / ".gradle/caches/modules-2/files-2.1/androidx.compose.material"
    archives = list(cache.glob("material-icons-*-android/1.7.0/*/*-sources.jar"))
    for archive in archives:
        with zipfile.ZipFile(archive) as jar:
            matches = [entry for entry in jar.namelist() if entry.endswith(f"/{name}.kt")]
            if not matches:
                continue
            source = jar.read(matches[0]).decode("utf-8")
            blocks = re.findall(r"materialPath\s*\{([\s\S]*?)\n\s*\}", source)
            if not blocks:
                continue
            converted = []
            # Map vector DSL operations into SVG commands, retaining relative
            # geometry and every subpath in multi-part icons.
            replacements = {"moveTo": "M", "lineTo": "L", "curveTo": "C",
                            "reflectiveCurveTo": "S", "horizontalLineTo": "H",
                            "verticalLineTo": "V", "close": "Z"}
            for block in blocks:
                body = re.sub(r"(?m)^\s*//.*$", "", block)
                for operation, command in replacements.items():
                    body = re.sub(rf"\b{operation}(Relative)?\s*\(",
                                  lambda m: command.lower() if m.group(1) else command, body)
                body = re.sub(r"[fF]\b", "", body)
                body = re.sub(r"\)\s*([A-Z])", r" \1", body)
                body = body.replace("(", " ").replace(")", " ").replace(",", " ")
                converted.append(re.sub(r"\s+", " ", body).strip())
            return " ".join(converted)
    raise FileNotFoundError(f"Material icon source not found: {name}")


class MaterialIcon(BaseMaterialIcon):
    TOKEN = __import__("re").compile(r"([MLCScszHhVvZzmlc])|([-+]?(?:\d*\.\d+|\d+\.?\d*)(?:[eE][-+]?\d+)?)")


class SizedIcon(Flowable):
    def __init__(self, path, size=15 * mm):
        super().__init__()
        self.width = self.height = size
        self.path = path

    def draw(self):
        icon = MaterialIcon(self.path, size=self.width)
        icon.canv = self.canv
        icon.draw()


class GenogramSample(Flowable):
    def __init__(self, kind, width=32 * mm, height=10 * mm):
        super().__init__()
        self.kind, self.width, self.height = kind, width, height

    def draw(self):
        c = self.canv
        w, h = self.width, self.height
        c.saveState()
        black = colors.black
        red = colors.HexColor("#D32F2F")
        green = colors.HexColor("#2E7D32")
        gray = colors.HexColor("#616161")
        blue = colors.HexColor("#0000FF")
        x, y = w / 2, h / 2
        if self.kind in {"square", "circle", "diamond", "ego", "death", "person_years"}:
            r = min(2.3 * mm if self.kind == "person_years" else 3.1 * mm, h * 0.29)
            c.setStrokeColor(black)
            c.setLineWidth(1.1)
            if self.kind == "square":
                c.rect(x-r, y-r, 2*r, 2*r, stroke=1, fill=0)
            elif self.kind == "circle":
                c.circle(x, y, r, stroke=1, fill=0)
            elif self.kind == "diamond":
                p = c.beginPath(); p.moveTo(x, y+r); p.lineTo(x+r, y); p.lineTo(x, y-r); p.lineTo(x-r, y); p.close()
                c.drawPath(p, stroke=1, fill=0)
            elif self.kind == "ego":
                c.setLineWidth(1.5); c.rect(x-r, y-r, 2*r, 2*r, stroke=1, fill=0)
                c.setLineWidth(.6); c.rect(x-r+1.2*mm, y-r+1.2*mm, 2*r-2.4*mm, 2*r-2.4*mm, stroke=1, fill=0)
            elif self.kind == "death":
                c.circle(x, y, r, stroke=1, fill=0)
                c.setStrokeColor(red); c.setLineWidth(1.3)
                c.line(x-r, y-r, x+r, y+r); c.line(x-r, y+r, x+r, y-r)
            else:
                c.rect(x-r, y+1.2*mm, 2*r, 2*r, stroke=1, fill=0)
                c.setFont("Arial", 6); c.setFillColor(INK)
                c.drawCentredString(x, y-1.2*mm, "Nome")
                c.drawCentredString(x, y-3.4*mm, "2000")
        elif self.kind.startswith("union") or self.kind.startswith("filiation"):
            c.setLineWidth(1.5)
            color = black
            if self.kind == "union_gray": color = gray
            if self.kind == "union_dash": c.setDash(4, 3)
            if self.kind == "filiation_adopt": color = blue; c.setDash(3, 3)
            if self.kind == "filiation_creation": color = gray; c.setDash(1, 3)
            c.setStrokeColor(color)
            left, right = 2*mm, w-2*mm
            if self.kind in {"filiation_branch", "filiation_adopt", "filiation_creation", "filiation_bio"}:
                mid, top, bottom = x, h-1.5*mm, 1.2*mm
                c.line(mid, top, mid, y)
                c.line(mid, y, right-5*mm, y)
                c.line(right-5*mm, y, right-5*mm, bottom)
            else:
                c.line(left, y, right, y)
                if self.kind in {"union_separated", "union_divorced"}:
                    c.setDash(); c.setStrokeColor(red); c.setLineWidth(1.5)
                    c.line(x-2*mm, y-2.5*mm, x+1*mm, y+2.5*mm)
                    if self.kind == "union_divorced":
                        c.line(x-5*mm, y-2.5*mm, x-2*mm, y+2.5*mm)
        elif self.kind.startswith("bond"):
            c.setLineWidth(1.4)
            color = green
            if self.kind == "bond_conflict": color = red
            if self.kind in {"bond_distant", "bond_broken"}: color = gray if self.kind == "bond_distant" else red
            c.setStrokeColor(color)
            if self.kind == "bond_conflict":
                p = c.beginPath(); p.moveTo(2*mm, y)
                for i in range(1, 13): p.lineTo(2*mm + (w-4*mm)*i/12, y + (2*mm if i % 2 else -2*mm))
                c.drawPath(p, stroke=1, fill=0)
            else:
                if self.kind == "bond_distant": c.setDash(3, 2)
                count = 1 if self.kind in {"bond_near", "bond_distant", "bond_broken"} else (2 if self.kind == "bond_close" else 3)
                for i in range(count):
                    yy = 2*mm + i*1.6*mm
                    p = c.beginPath(); p.moveTo(2*mm, yy)
                    p.curveTo(w*.28, yy+4*mm, w*.72, yy+4*mm, w-2*mm, yy)
                    c.drawPath(p, stroke=1, fill=0)
                if self.kind == "bond_broken":
                    c.setDash(); c.setStrokeColor(red); c.setLineWidth(1.2)
                    c.line(x-2*mm, y-2.5*mm, x-2*mm, y+2.5*mm)
                    c.line(x+2*mm, y-2.5*mm, x+2*mm, y+2.5*mm)
        elif self.kind.startswith("layout"):
            c.setFont("Arial-Bold", 7); c.setFillColor(ACCENT)
            c.drawCentredString(x, y-2, {"layout_generations":"↑ Gerações ↓", "layout_drag":"↔ Arraste", "layout_auto":"Auto"}[self.kind])
        c.restoreState()


def build_pdf():
    OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    doc = SimpleDocTemplate(str(OUTPUT), pagesize=A4, rightMargin=2 * cm,
                            leftMargin=2 * cm, topMargin=1.45 * cm,
                            bottomMargin=1.15 * cm, title="Legenda completa do Genograma",
                            author="GenoMap")
    base = getSampleStyleSheet()
    title = ParagraphStyle("Title", parent=base["Title"], fontName="Arial-Bold",
                           fontSize=19, leading=23, textColor=INK, alignment=TA_LEFT,
                           spaceAfter=4)
    subtitle = ParagraphStyle("Subtitle", parent=base["BodyText"], fontName="Arial",
                             fontSize=9, leading=12, textColor=MUTED, spaceAfter=9)
    head = ParagraphStyle("Head", parent=base["BodyText"], fontName="Arial-Bold",
                          fontSize=9, leading=11, textColor=colors.white)
    body = ParagraphStyle("Body", parent=base["BodyText"], fontName="Arial",
                          fontSize=8.1, leading=9.5, textColor=INK)
    section = ParagraphStyle("Section", parent=body, fontName="Arial-Bold",
                             fontSize=8.5, leading=10, textColor=ACCENT)

    groups = [
        ("UNIÕES", [
            ("Favorite", "Ativo", "Casamento, namoro ou união em andamento."),
            ("SyncDisabled", "Separado", "Relação conjugal encerrada por separação."),
            ("HeartBroken", "Divorciado", "Relação conjugal encerrada por divórcio."),
        ]),
        ("FILIAÇÕES", [
            ("FamilyRestroom", "Biológico", "Vínculo de filiação biológica."),
            ("VolunteerActivism", "Adotivo", "Vínculo de adoção."),
            ("Home", "Criação", "Vínculo de cuidado ou criação sem filiação biológica."),
        ]),
        ("AFINIDADES EMOCIONAIS", [
            ("Favorite", "Muito próximo", "Vínculo emocional muito intenso."),
            ("FavoriteBorder", "Próximo", "Vínculo emocional positivo ou de proximidade."),
            ("SocialDistance", "Distante", "Relação com pouco contato ou baixa proximidade."),
            ("Warning", "Conflituoso", "Relação marcada por conflito."),
            ("HeartBroken", "Rompido", "Vínculo emocional interrompido."),
        ]),
    ]
    rows = [[Paragraph("Imagem", head), Paragraph("Descrição", head)]]
    row_heights = [9 * mm]
    styles = [
        ("BACKGROUND", (0, 0), (-1, 0), ACCENT),
        ("BOX", (0, 0), (-1, -1), 0.55, BORDER),
        ("INNERGRID", (0, 0), (-1, -1), 0.35, BORDER),
        ("VALIGN", (0, 0), (-1, -1), "MIDDLE"),
        ("ALIGN", (0, 0), (0, -1), "CENTER"),
        ("LEFTPADDING", (0, 0), (-1, -1), 9),
        ("RIGHTPADDING", (0, 0), (-1, -1), 9),
        ("TOPPADDING", (0, 0), (-1, -1), 3),
        ("BOTTOMPADDING", (0, 0), (-1, -1), 3),
    ]
    paths = {}
    for group_name, items in groups:
        rows.append([Paragraph(group_name, section), ""])
        row_heights.append(6.5 * mm)
        styles.append(("SPAN", (0, len(rows) - 1), (1, len(rows) - 1)))
        styles.append(("BACKGROUND", (0, len(rows) - 1), (-1, len(rows) - 1), LIGHT))
        for icon_name, label, description in items:
            paths.setdefault(icon_name, icon_path(icon_name))
            rows.append([SizedIcon(paths[icon_name]), Paragraph(f"<b>{label}</b><br/>{description}", body)])
            row_heights.append(14.2 * mm)
    table = Table(rows, colWidths=[34 * mm, 138 * mm], rowHeights=row_heights)
    table.setStyle(TableStyle(styles))
    def make_key_table(groups_for_page):
        key_rows = [[Paragraph("Representação", head), Paragraph("Significado", head)]]
        heights = [8 * mm]
        commands = [
            ("BACKGROUND", (0, 0), (-1, 0), ACCENT),
            ("BOX", (0, 0), (-1, -1), .55, BORDER),
            ("INNERGRID", (0, 0), (-1, -1), .35, BORDER),
            ("VALIGN", (0, 0), (-1, -1), "MIDDLE"),
            ("ALIGN", (0, 0), (0, -1), "CENTER"),
            ("LEFTPADDING", (0, 0), (-1, -1), 7),
            ("RIGHTPADDING", (0, 0), (-1, -1), 7),
            ("TOPPADDING", (0, 0), (-1, -1), 2),
            ("BOTTOMPADDING", (0, 0), (-1, -1), 2),
        ]
        for label, items in groups_for_page:
            key_rows.append([Paragraph(label.upper(), section), ""])
            heights.append(5.5 * mm)
            commands.extend([("SPAN", (0, len(key_rows)-1), (1, len(key_rows)-1)),
                             ("BACKGROUND", (0, len(key_rows)-1), (-1, len(key_rows)-1), LIGHT)])
            for kind, name, description in items:
                key_rows.append([GenogramSample(kind), Paragraph(f"<b>{name}</b><br/>{description}", body)])
                heights.append(11.3 * mm)
        key = Table(key_rows, colWidths=[39 * mm, 133 * mm], rowHeights=heights)
        key.setStyle(TableStyle(commands))
        return key

    people_and_family = [
        ("Representações das pessoas", [
            ("square", "Quadrado", "pessoa identificada como masculina."),
            ("circle", "Círculo", "pessoa identificada como feminina."),
            ("diamond", "Losango", "pessoa não-binária, outro gênero ou gênero não informado."),
            ("ego", "Símbolo duplo", "paciente central do genograma, também chamado de ego."),
            ("person_years", "Nome e ano abaixo", "identificação do membro e referência de nascimento ou ciclo de vida."),
        ]),
        ("Status vital", [
            ("death", "X sobre o símbolo", "indica pessoa falecida."),
            ("person_years", "Anos abaixo do nome", "quando disponível, mostra nascimento e falecimento."),
        ]),
        ("Vínculos conjugais e uniões", [
            ("union_black", "Linha contínua preta", "casamento formal entre dois membros."),
            ("union_gray", "Linha contínua cinza", "união registrada sem marca de casamento formal."),
            ("union_dash", "Linha tracejada", "união estável, namoro ou vínculo conjugal menos formalizado."),
            ("union_separated", "Um traço vermelho", "separação do casal."),
            ("union_divorced", "Dois traços vermelhos", "divórcio."),
        ]),
        ("Filiações", [
            ("filiation_bio", "Linha contínua preta", "filiação biológica."),
            ("filiation_adopt", "Linha tracejada azul", "filiação adotiva."),
            ("filiation_creation", "Linha pontilhada cinza-escura", "vínculo de cuidado ou criação sem filiação biológica ou adotiva."),
            ("filiation_branch", "Conexão descendente", "liga pais ou responsáveis ao filho representado em geração abaixo."),
        ]),
    ]
    emotional_and_layout = [
        ("Laços emocionais", [
            ("bond_near", "Linha verde curva", "proximidade emocional."),
            ("bond_close", "Duas ou três curvas verdes", "vínculo muito próximo, intenso ou fundido."),
            ("bond_conflict", "Ziguezague vermelho", "relação conflituosa."),
            ("bond_broken", "Linha cortada", "vínculo rompido."),
            ("bond_distant", "Linha cinza tracejada", "relação distante."),
        ]),
        ("Leitura do layout", [
            ("layout_generations", "Gerações", "membros acima tendem a representar ascendentes; membros abaixo, descendentes."),
            ("layout_drag", "Arraste manual", "posições podem ser ajustadas para melhorar a leitura clínica."),
            ("layout_auto", "Organização automática", "o layout busca aproximar parentes, uniões e descendentes sem alterar os dados."),
        ]),
    ]

    doc.build([
        Paragraph("Ícones das relações no Genograma", title),
        Paragraph("Tipos de filiação, estados de união e afinidades emocionais representados nas listas do aplicativo.", subtitle),
        table,
        Spacer(1, 5),
        Paragraph("Os símbolos reproduzem os mesmos ícones Material preenchidos utilizados nas listas do genograma.", subtitle),
        PageBreak(),
        Paragraph("Representações e vínculos no Genograma", title),
        Paragraph("Formas, linhas e convenções visuais conforme a legenda disponível no aplicativo.", subtitle),
        make_key_table(people_and_family),
        PageBreak(),
        Paragraph("Laços emocionais e leitura do layout", title),
        Paragraph("As amostras ilustram as linhas e marcações usadas para interpretar os vínculos no diagrama.", subtitle),
        make_key_table(emotional_and_layout),
    ])


if __name__ == "__main__":
    build_pdf()
    print(OUTPUT)
