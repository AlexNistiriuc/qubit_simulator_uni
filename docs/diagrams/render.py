from pathlib import Path
import os
import tempfile
os.environ.setdefault('MPLCONFIGDIR', str(Path(tempfile.gettempdir()) / 'qubit-matplotlib'))
import matplotlib
matplotlib.use('Agg')
import matplotlib.pyplot as plt
from matplotlib.patches import Rectangle, FancyBboxPatch, FancyArrowPatch, Ellipse, Circle, Polygon
root=Path(__file__).resolve().parent
plt.rcParams.update({'font.family':'DejaVu Sans','font.size':11})
def canvas(title,w=14,h=9):
 fig,ax=plt.subplots(figsize=(w,h));ax.set_xlim(0,14);ax.set_ylim(0,9);ax.axis('off');fig.patch.set_facecolor('#f8fafc');ax.set_title(title,fontsize=20,fontweight='bold',pad=20,color='#172c49');return fig,ax

def box(ax,x,y,w,h,title,body='',rounded=False):
 p=FancyBboxPatch((x,y),w,h,boxstyle='round,pad=0.04' if rounded else 'square,pad=0',fc='white',ec='#294f7a',lw=1.5);ax.add_patch(p)
 ax.text(x+w/2,y+h-.25,title,ha='center',va='center',weight='bold',fontsize=11)
 if body:
  ax.plot([x,x+w],[y+h-.52]*2,color='#294f7a',lw=1)
  ax.text(x+.12,y+h-.7,body,va='top',fontsize=9,linespacing=1.5)

def arrow(ax,a,b,label='',dashed=False,style='->',rad=0):
 ax.add_patch(FancyArrowPatch(a,b,arrowstyle=style,mutation_scale=15,edgecolor='#355576',facecolor='white' if style=='-|>' else '#355576',lw=1.4,linestyle='--' if dashed else '-',connectionstyle=f'arc3,rad={rad}'))
 if label: ax.text((a[0]+b[0])/2,(a[1]+b[1])/2+.15,label,ha='center',fontsize=9,bbox=dict(fc='#f8fafc',ec='none',pad=1))
def save(fig,name):
 fig.savefig(root/(name+'.png'),dpi=160,bbox_inches='tight');fig.savefig(root/(name+'.svg'),bbox_inches='tight');plt.close(fig)

fig,ax=canvas('UC - Le tre esigenze principali')
ax.add_patch(Rectangle((4,1),9,7,fc='white',ec='#294f7a',lw=1.5));ax.text(8.5,7.6,'Qubit Simulator',ha='center',weight='bold',fontsize=15)
ax.add_patch(Circle((1.7,5.4),.3,fill=False,lw=1.5));ax.plot([1.7,1.7],[5.1,4.1],c='#172c49');ax.plot([.9,2.5],[4.75,4.75],c='#172c49');ax.plot([1.7,.95],[4.1,3.25],c='#172c49');ax.plot([1.7,2.45],[4.1,3.25],c='#172c49');ax.text(1.7,2.8,'Studente',ha='center')
for y,label in [(6.3,'UC1 - Comporre e correggere\nun circuito a 1 o 2 qubit'),(4.5,'UC2 - Misurare e interpretare\nla distribuzione dei risultati'),(2.5,'UC3 - Ripetere un esperimento\ne riprendere la modifica')]:
 ax.add_patch(Ellipse((8.5,y),6.8,1.25,fc='#eef4ff',ec='#294f7a',lw=1.5));ax.text(8.5,y,label,ha='center',va='center');ax.plot([2.5,5.1],[4.75,y],color='#355576')
ax.text(7,.35,'Associazioni attore/caso d’uso. Nessun «include» o «extend»: non necessari qui.',ha='center',fontsize=10)
save(fig,'00-use-cases')

fig,ax=canvas('D1 - Classi del dominio e contratto di simulazione')
box(ax,.3,6.3,3.3,1.5,'CircuitSnapshot','+ qubitCount: int\n+ operations: List<\n    QuantumOperation>')
box(ax,5,6,3.6,1.9,'«interface» QuantumOperation','+ apply(StateVector): StateVector\n+ targets(): List<Integer>\n+ validateFor(int)\n+ label(): String')
box(ax,10.1,6.3,3.6,1.5,'StateVector','+ qubitCount: int\n+ amplitudes: List<Complex>')
box(ax,3.4,3.3,3.4,1.5,'SingleQubitGate','+ gate: Gate\n+ target: int')
box(ax,7.7,3.3,3.4,1.5,'ControlledNot','+ control: int\n+ target: int')
box(ax,.3,.6,3.5,1.55,'«interface» SimulationEngine','+ measure(CircuitSnapshot, int)\n    : MeasurementResult')
box(ax,5,.6,3.6,1.55,'StateVectorSimulator','- random: DoubleSupplier\n+ evolve(CircuitSnapshot): StateVector')
box(ax,10,.6,3.7,1.55,'MeasurementResult','+ counts: List<Integer>\n+ probabilities: List<Double>')
arrow(ax,(3.6,7),(5,7),'1       0..*',style='-');arrow(ax,(8.6,7),(10.1,7),'uses',True)
arrow(ax,(5.1,4.8),(6,6),'realizza',True,'-|>');arrow(ax,(9.4,4.8),(7.7,6),'realizza',True,'-|>')
arrow(ax,(5,1.4),(3.8,1.4),'realizza',True,'-|>');arrow(ax,(7.2,2.2),(7.2,5.95),'',True);ax.text(7.35,4.1,'invoca apply',rotation=90,fontsize=9,va='center')
arrow(ax,(8.6,1.4),(10,1.4),'produce',True)
ax.text(7,8.45,'Focus: Strategy. Altri dettagli matematici sono descritti nel testo.',ha='center',fontsize=10)
save(fig,'01-domain-classes')

fig,ax=canvas('D2 - Riferimenti fra gli oggetti della stessa sessione')
objects=[(.2,6.5,3.7,'navigator: Navigator','session, measurements'),(5,6.5,3.7,'session: SimulatorSession','un oggetto per la finestra'),(10,6.5,3.7,'engine: StateVectorSimulator','random = Random::nextDouble'),(.2,3.8,3.7,'editor: SimulatorController','vista editor corrente'),(5,3.8,3.7,'circuit: Circuit','qubitCount = 2\noperations = [H(q0), CNOT(0,1)]'),(10,3.8,3.7,'history: CommandHistory','undo = [addCnot, addH]'),(.2,.8,3.7,'runner: MeasurementRunner','un Task attivo alla volta'),(7.5,.8,4.5,'addCnot: AddGateCommand','receiver = circuit')]
for x,y,w,title,body in objects:
 box(ax,x,y,w,1.4,title,body)
 ax.plot([x+.2,x+w-.2],[y+1.03,y+1.03],color='#172c49',lw=.6)
for a,b,label in [((3.9,7.2),(5,7.2),'session'),((8.7,7.2),(10,7.2),'engine'),((6.8,6.5),(6.8,5.2),'circuit'),((8.7,6.5),(11.8,5.2),'history'),((3.9,4.5),(5,6.5),'session'),((2,5.2),(2,6.5),'navigator'),((3.9,1.5),(5,6.5),'session'),((11.8,3.8),(9.8,2.2),'undo[0]'),((7.5,2.2),(6.8,3.8),'circuit')]: arrow(ax,a,b,label)
ax.plot([3.9,4.3,4.3],[7,7,1.5],c='#355576',lw=1.2);arrow(ax,(4.3,1.5),(3.9,1.5));ax.text(4.4,2.7,'measurements',rotation=90,fontsize=9)
ax.text(7,8.55,'Oggetti con nome istanza:Tipo sottolineato; linee = riferimenti effettivi.',ha='center',fontsize=10)
ax.text(7,.15,'addH e gli oggetti delle operazioni sono omessi per leggibilità; vedi il sorgente PlantUML.',ha='center',fontsize=10)
save(fig,'02-runtime-objects')

fig,ax=canvas('D3 - Sequenza della misura asincrona',15,10)
xs=[1.1,3.45,5.8,8.15,10.45,12.8]
for x,name in zip(xs,['Vista / Controller','Navigator','Runner','Task / worker','Session','Engine']):
 box(ax,x-.95,7.65,1.9,.7,name);ax.plot([x,x],[.65,7.65],ls='--',c='#9aaabd',lw=1)
def msg(i,j,y,label,dash=False): arrow(ax,(xs[i],y),(xs[j],y),label,dash)
msg(0,1,7.1,'measure()');msg(1,2,6.55,'measure(callbacks)');msg(2,4,6,'snapshot()');msg(4,2,5.45,'CircuitSnapshot',True)
ax.text(5.8,5,'running := true; blocca la vista',ha='center',fontsize=9,bbox=dict(fc='#e4edff',ec='none'))
msg(2,3,4.6,'start()',False);msg(3,4,4,'measure(snapshot, 1000)');msg(4,5,3.45,'measure(...)');msg(5,4,2.9,'MeasurementResult',True);msg(4,3,2.35,'risultato',True)
msg(3,2,1.8,'succeeded sul thread FX',True);msg(2,1,1.25,'running=false; callback');msg(1,0,.75,'carica istogramma',True)
ax.text(10.5,8.8,'Calcolo sul worker; aggiornamento vista sul thread FX.',ha='center',fontsize=10)
save(fig,'03-measure-sequence')

fig,ax=canvas('D4 - Attività: correggere un circuito senza perderne la storia')
ax.add_patch(Circle((7,8.2),.1,color='#172c49'));box(ax,4.7,6.9,4.6,.7,'Mostra circuito dalla sessione',rounded=True);arrow(ax,(7,8.1),(7,7.6))
ax.add_patch(Polygon([(7,6.55),(8.2,5.9),(7,5.25),(5.8,5.9)],fc='#eef4ff',ec='#294f7a'));ax.text(7,5.9,'Azione?',ha='center',va='center')
arrow(ax,(7,6.9),(7,6.55))
for x,title,body in [(.3,'Aggiungi / rimuovi / svuota','Crea un EditCommand'),(5,'Annulla','undo() se disponibile'),(9.7,'Ripristina','redo() se disponibile')]:
 box(ax,x,3.9,4,.95,title,body,rounded=True)
arrow(ax,(5.8,5.9),(2.3,4.85),'[modifica]');arrow(ax,(7,5.25),(7,4.85),'[undo]');arrow(ax,(8.2,5.9),(11.7,4.85),'[redo]')
box(ax,.3,1.9,4,1.2,'Esegui e registra','Se riesce: push undo, clear redo\nSe fallisce: storia invariata',rounded=True)
box(ax,5,1.9,4,1.2,'Sposta undo → redo','Dopo l’annullamento riuscito',rounded=True)
box(ax,9.7,1.9,4,1.2,'Sposta redo → undo','Dopo la riesecuzione riuscita',rounded=True)
for x in [2.3,7,11.7]: arrow(ax,(x,3.9),(x,3.1))
ax.add_patch(Polygon([(7,1.6),(7.35,1.25),(7,.9),(6.65,1.25)],fc='white',ec='#294f7a'))
arrow(ax,(2.3,1.9),(6.65,1.25));arrow(ax,(7,1.9),(7,1.6));arrow(ax,(11.7,1.9),(7.35,1.25))
box(ax,4.7,.1,4.6,.7,'Ridisegna dalla sessione',rounded=True);arrow(ax,(7,.9),(7,.8))
arrow(ax,(9.3,.45),(12,.45));ax.add_patch(Circle((12.2,.45),.15,fill=False,ec='#172c49'));ax.add_patch(Circle((12.2,.45),.09,color='#172c49'))
ax.text(7,8.7,'Una singola azione per volta. Le operazioni non disponibili sono disabilitate.',ha='center',fontsize=10)
save(fig,'04-edit-activity')

fig,ax=canvas('D5 - Stati del coordinatore di misura')
ax.add_patch(Circle((1,7.5),.1,color='#172c49'))
box(ax,3.5,6.6,7,1.5,'Pronto','running = false\nla vista può ricevere richieste',rounded=True)
box(ax,3.5,3.8,7,1.5,'In calcolo','running = true\nun solo Task attivo; input = snapshot',rounded=True)
box(ax,.3,.6,4,1.3,'Successo','finish(); mostra risultato',rounded=True)
box(ax,5,.6,4,1.3,'Fallimento','finish(); mostra errore',rounded=True)
box(ax,9.7,.6,4,1.3,'Annullato','finish(); nessun risultato',rounded=True)
arrow(ax,(1.1,7.5),(3.5,7.35));arrow(ax,(7,6.6),(7,5.3),'misura [non running] / crea Task')
arrow(ax,(3.5,4.4),(2.3,1.9),'succeeded');arrow(ax,(7,3.8),(7,1.9),'failed');arrow(ax,(10.5,4.4),(11.7,1.9),'cancelled')
ax.text(7,2.6,'Da ogni esito: running torna false prima della callback.',ha='center',fontsize=10)
ax.text(7,.1,'Una richiesta durante il calcolo è ignorata; la vista è anche disabilitata tramite binding.',ha='center',fontsize=10)
ax.plot([2.3,.1,.1,3.5],[.6,.6,7.35,7.35],c='#355576',lw=1);arrow(ax,(.1,7.35),(3.5,7.35))
ax.plot([7,7],[.6,.35],c='#355576');ax.plot([11.7,11.7],[.6,.35],c='#355576');ax.plot([.1,11.7],[.35,.35],c='#355576');ax.plot([.1,.1],[.35,.6],c='#355576')
save(fig,'05-measure-states')

# Keep generated SVG source free of trailing whitespace.
for svg in root.glob("*.svg"):
    svg.write_text("\n".join(line.rstrip() for line in svg.read_text().splitlines()) + "\n")
