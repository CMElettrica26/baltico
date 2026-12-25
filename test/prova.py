import subprocess,time,os,json,re
os.makedirs('esito',exist_ok=True);R=[];P='it.quattro.baltico'
def a(*c):return subprocess.run(['adb','shell',*c],capture_output=True,text=True).stdout
def foto(n):open(f'esito/{n}.png','wb').write(subprocess.run(['adb','exec-out','screencap','-p'],capture_output=True).stdout)
def ok(n,v):R.append(f"{'OK' if v else 'ERRORE'} {n}");print(R[-1],flush=True)
def geo(la,lo):
    for _ in range(4):subprocess.run(['adb','emu','geo','fix',str(lo),str(la)]);time.sleep(6)
note=lambda:a('dumpsys','notification','--noredact')
log=lambda:a('logcat','-d')
print(subprocess.run(['adb','install','-r','android/out/Baltico.apk'],capture_output=True,text=True))
ok('installata',P in a('pm','list','packages'))
for p in('ACCESS_FINE_LOCATION','ACCESS_COARSE_LOCATION','POST_NOTIFICATIONS'):a('pm','grant',P,'android.permission.'+p)
a('cmd','location','set-location-enabled','true');geo(54.70,25.30)
a('logcat','-c');a('am','start','-W','-n',P+'/.MainActivity');time.sleep(12);foto('1-aperta')
l=log();ok('pagina aperta e sicura','BALTICO aperta 1 sicura true' in l)
s=a('dumpsys','activity','services',P);ok('servizio in primo piano','isForeground=true' in s);ok('tipo posizione',bool(re.search(r'(types=0x0*8|foregroundServiceType=0x0*8|types=0*8)\b',s)));open('esito/servizio.txt','w').write(s)
ok('notifica fissa','Baltico vi segue' in note())
geo(54.6799,25.2864);open('esito/posizione.txt','w').write(a('dumpsys','location')[:40000]);ok('posizione alla pagina','BALTICO pos 54.680 25.286' in log());ok('niente doppione con app aperta','due passi da UNO' not in note())
a('input','keyevent','HOME');time.sleep(2);a('input','keyevent','SLEEP');time.sleep(4)
geo(54.6834,25.2894);time.sleep(8);ok('avviso a schermo spento','due passi da DUE' in note())
geo(54.70,25.30);geo(54.6834,25.2894);n=note();ok('un solo avviso per posto',len(set(re.findall(r'\|(\d+)\|null\|\d+',n)))<=6)
al=a('dumpsys','alarm');ok('avvisi programmati',al.count(P)>2)
T=json.load(open('android/assets/avvisi.json'))[0]['q']/1000+25
time.sleep(max(0,T-time.time()))
ok('avviso del programma a schermo spento','AVVISO PROGRAMMA' in note())
a('input','keyevent','WAKEUP');a('wm','dismiss-keyguard');time.sleep(2);a('cmd','statusbar','expand-notifications');time.sleep(3);foto('2-notifiche')
a('cmd','statusbar','collapse');a('am','start','-n',P+'/.MainActivity','--es','posto','uno');time.sleep(4);ok('apre la scheda','BALTICO scheda uno' in log());foto('3-scheda')
a('am','startservice','-n',P+'/.Segui','-a','ferma');a('am','force-stop',P);time.sleep(1);a('am','start','-W','-n',P+'/.MainActivity');time.sleep(8);ok('dati conservati','BALTICO aperta 2' in log())
ok('nessun arresto','FATAL EXCEPTION' not in log())
subprocess.run(['adb','reboot']);subprocess.run(['adb','wait-for-device'])
for _ in range(60):
    if a('getprop','sys.boot_completed').strip()=='1':break
    time.sleep(3)
time.sleep(45);a('input','keyevent','82');time.sleep(5);ok('avvisi dopo il riavvio',a('dumpsys','alarm').count(P)>1)
open('esito/log.txt','w').write('\n'.join(x for x in log().splitlines() if 'Baltico' in x or 'BALTICO' in x or P in x)[-60000:]);open('esito/esito.txt','w').write('\n'.join(R))
