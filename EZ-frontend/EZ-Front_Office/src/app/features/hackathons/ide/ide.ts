import { Component, AfterViewInit, ElementRef, ViewChild, OnInit, OnDestroy } from '@angular/core';
import * as monaco from 'monaco-editor';
// Buttons component no longer used here
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { firstValueFrom } from 'rxjs';
import { ActivatedRoute } from '@angular/router';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HackathonService, Hackathon } from '../../../services/hackathon.service';
import { EquipeService, Equipe } from '../../../services/equipe.service';

@Component({
  selector: 'app-ide',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './ide.html',
  styleUrls: ['./ide.css'],
})
export class IdeComponent implements AfterViewInit, OnInit, OnDestroy {
  @ViewChild('editorContainer', { static: true }) editorContainer!: ElementRef;
  @ViewChild('resizer', { static: true }) resizer!: ElementRef;

  editor!: monaco.editor.IStandaloneCodeEditor;
  codeOutput: string = '';
  code: string = '';
  // store per-defi editor content in-memory
  perDefiCode: { [defiId: string]: string } = {};
  // Placeholder question object used by the template
  question: any = {
    title: 'Titre du problème',
    description: 'Description du problème...',
    example: '',
    constraints: []
  };
  defis: any[] = [];
  currentIndex: number = 0;
  hackathonId: number | null = null;
  hackathon: Hackathon | null = null;
  myTeamCode: string | null = null;
  joinCodeInput: string = '';
  showJoinModal: boolean = false;
  joinError: string | null = null;
  // Stopwatch per challenge
  elapsedSeconds: number = 0;
  timerDisplay: string = '00:00';
  private timerInterval: any = null;
  // Resizer state
  private startY: number = 0;
  private startHeight: number = 0;
  private mouseMoveListener: any = null;
  private mouseUpListener: any = null;
  languageMap: any = {
  java: 62,
  python: 71,
  cpp: 54,
  javascript: 63
};

  // current selected language for running code (defaults to javascript)
  currentRunLang: string = 'javascript';
  // validation status for testcases: 'none' | 'success' | 'failure'
  validationStatus: 'none' | 'success' | 'failure' = 'none';
  // Leaderboard UI state
  showLeaderboard: boolean = false;
  leaderboard: any[] = [];
  leaderboardLoading: boolean = false;
  leaderboardError: string | null = null;
  private leaderboardInterval: any = null;
  

  constructor(
    private http: HttpClient, 
    private route: ActivatedRoute, 
    private hackathonService: HackathonService,
    private equipeService: EquipeService
  ) {}

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('hackathonId');
    if (idParam) {
      this.hackathonId = +idParam;
      this.loadHackathon(this.hackathonId);
    }

    // Récupérer le code d'équipe depuis les query params
    this.route.queryParams.subscribe(params => {
      if (params['teamCode']) {
        this.myTeamCode = params['teamCode'];
      }
    });

    // Charger l'équipe de l'utilisateur si elle existe
    this.loadUserTeam();
  }

  private loadUserTeam() {
    const userId = Number(localStorage.getItem('userId') || '1');
    this.equipeService.getUserEquipe(userId).subscribe({
      next: (equipe) => {
        if (equipe && equipe.teamCode) {
          this.myTeamCode = equipe.teamCode;
          console.log('Équipe de l\'utilisateur chargée:', equipe);
        }
      },
      error: (err) => {
        console.log('Pas d\'équipe pour cet utilisateur ou erreur:', err);
      }
    });
  }

  private loadHackathon(hackathonId: number) {
    this.hackathonService.getById(hackathonId).subscribe({
      next: (hack) => {
        this.hackathon = hack;
        // Les défis sont inclus dans la réponse (cascade JPA)
        const defisFromHack = (hack as any).defis ?? [];
        if (defisFromHack.length > 0) {
          this.defis = defisFromHack;
          this.currentIndex = 0;
          this.setQuestionFromIndex(0);
        } else {
          // Fallback : appel séparé si les défis ne sont pas inclus
          this.loadDefisForHackathon(hackathonId);
        }
      },
      error: (err) => {
        console.error('Erreur loading hackathon:', err);
        // Fallback direct sur les défis
        this.loadDefisForHackathon(hackathonId);
      }
    });
  }

  private loadDefisForHackathon(hackathonId: number) {
    const url = `http://localhost:8888/hackathons/defis/hackathon/${hackathonId}`;
    this.http.get<any[]>(url).subscribe({
      next: (res) => {
        this.defis = res ?? [];
        this.currentIndex = 0;
        if (this.defis.length > 0) {
          this.setQuestionFromIndex(this.currentIndex);
        } else {
          this.question = { title: 'Aucun défi', description: 'Pas de défi pour ce hackathon', example: '', constraints: [] };
        }
      },
      error: (err) => {
        console.error('Erreur loading defis:', err);
        this.question = { title: 'Erreur', description: 'Impossible de charger les défis', example: '', constraints: [] };
      }
    });
  }

  setQuestionFromIndex(index: number) {
    // save current editor content for previous defi (if any)
    try {
      const prevId = this.question?.id_defi;
      if (prevId !== undefined && prevId !== null) {
        if (this.editor) this.perDefiCode[String(prevId)] = this.editor.getValue();
        else this.perDefiCode[String(prevId)] = this.code;
      }
    } catch (e) { /* non-blocking */ }

    this.currentIndex = index;
    const d = this.defis[index];
    this.question = {
      title: d?.title ?? 'Titre manquant',
      description: d?.description ?? '',
      example: d?.example ?? '',
      constraints: d?.constraints ?? [],
      difficulty: d?.difficulty ?? null,
      scoreMax: d?.scoreMax ?? null,
      id_defi: d?.id_defi ?? d?.id ?? null
    };
    // reset UI state for this challenge
    this.validationStatus = 'none';
    this.codeOutput = '';
    this.code = '';

    // load saved code for this defi if available, otherwise use starter or empty template
    const newId = this.question?.id_defi;
    const saved = (newId !== undefined && newId !== null) ? this.perDefiCode[String(newId)] : undefined;
    const initialCode = saved ?? (d?.starterCode ?? d?.template ?? `// Écrivez votre solution ici\n`);
    if (this.editor) {
      try { this.editor.setValue(initialCode); } catch (e) { this.code = initialCode; }
    } else {
      this.code = initialCode;
    }

    // reset and start stopwatch for this challenge
    this.resetTimer();
    this.startTimer();
  }

  ngAfterViewInit() {
    this.editor = monaco.editor.create(this.editorContainer.nativeElement, {
      value: `console.log('Hello Monaco!');`,
      language: 'javascript', // tu peux changer le langage
      theme: 'vs-dark',
      automaticLayout: true
    });
    // Ensure editor container has an initial explicit height for resizing
    try {
      const el = this.editorContainer.nativeElement as HTMLElement;
      if (!el.style.height) el.style.height = '360px';
      // trigger layout after a brief delay to ensure DOM size is applied
      setTimeout(() => this.editor.layout(), 50);
    } catch (e) {
      console.warn('Could not set initial editor height', e);
    }

    // Setup resizer mouse handlers
    this.setupResizer();
  }

  private setupResizer() {
    if (!this.resizer || !this.editorContainer) return;
    const resEl = this.resizer.nativeElement as HTMLElement;
    resEl.addEventListener('mousedown', (e: MouseEvent) => this.onResizerMouseDown(e));
  }

  private onResizerMouseDown(e: MouseEvent) {
    e.preventDefault();
    this.startY = e.clientY;
    this.startHeight = (this.editorContainer.nativeElement as HTMLElement).getBoundingClientRect().height;

    this.mouseMoveListener = (ev: MouseEvent) => {
      const delta = ev.clientY - this.startY;
      const newHeight = Math.max(120, this.startHeight + delta);
      (this.editorContainer.nativeElement as HTMLElement).style.height = newHeight + 'px';
      try { this.editor.layout(); } catch (err) {}
    };

    this.mouseUpListener = () => {
      document.removeEventListener('mousemove', this.mouseMoveListener);
      document.removeEventListener('mouseup', this.mouseUpListener);
      this.mouseMoveListener = null;
      this.mouseUpListener = null;
    };

    document.addEventListener('mousemove', this.mouseMoveListener);
    document.addEventListener('mouseup', this.mouseUpListener);
  }



  nextDefi() {
    if (this.currentIndex < this.defis.length - 1) {
      this.currentIndex++;
      this.setQuestionFromIndex(this.currentIndex);
    }
  }

  prevDefi() {
    if (this.currentIndex > 0) {
      this.currentIndex--;
      this.setQuestionFromIndex(this.currentIndex);
    }
  }

  formatTime(seconds: number): string {
    const hrs = Math.floor(seconds / 3600);
    const mins = Math.floor((seconds % 3600) / 60);
    const secs = seconds % 60;
    if (hrs > 0) {
      return `${String(hrs).padStart(2,'0')}:${String(mins).padStart(2,'0')}:${String(secs).padStart(2,'0')}`;
    }
    return `${String(mins).padStart(2,'0')}:${String(secs).padStart(2,'0')}`;
  }

  startTimer() {
    this.stopTimer();
    this.timerInterval = setInterval(() => {
      this.elapsedSeconds++;
      this.timerDisplay = this.formatTime(this.elapsedSeconds);
    }, 1000);
  }

  stopTimer() {
    if (this.timerInterval) {
      clearInterval(this.timerInterval);
      this.timerInterval = null;
    }
  }

  resetTimer() {
    this.stopTimer();
    this.elapsedSeconds = 0;
    this.timerDisplay = this.formatTime(0);
  }

  ngOnDestroy(): void {
    this.stopTimer();
    if (this.leaderboardInterval) {
      clearInterval(this.leaderboardInterval);
      this.leaderboardInterval = null;
    }
    // cleanup any active resizer listeners
    if (this.mouseMoveListener) {
      document.removeEventListener('mousemove', this.mouseMoveListener);
    }
    if (this.mouseUpListener) {
      document.removeEventListener('mouseup', this.mouseUpListener);
    }
  }

  toggleLeaderboard() {
    this.showLeaderboard = !this.showLeaderboard;
    console.debug('[IDE] toggleLeaderboard ->', this.showLeaderboard);
    if (this.showLeaderboard) {
      this.loadLeaderboard();
      // start polling every 5 seconds
      if (this.leaderboardInterval) clearInterval(this.leaderboardInterval);
      this.leaderboardInterval = setInterval(() => this.loadLeaderboard(), 5000);
    } else {
      if (this.leaderboardInterval) { clearInterval(this.leaderboardInterval); this.leaderboardInterval = null; }
    }
  }

  async loadLeaderboard() {
    this.leaderboardError = null;
    const hid = this.hackathonId ?? this.route.snapshot.paramMap.get('hackathonId');
    console.debug('[IDE] loadLeaderboard hid=', hid);
    if (!hid) { this.leaderboardError = 'Hackathon non défini'; this.leaderboard = []; return; }
    this.leaderboardLoading = true;
    try {
      // use validation service (runs on 8085) for classement
      const url = `http://localhost:8888/api/classement/${hid}`;
      console.debug('[IDE] loading leaderboard from', url);
      const res = await firstValueFrom(this.http.get<any[]>(url));
      console.debug('[IDE] leaderboard raw res=', res);
      this.leaderboard = (res ?? []).slice(0, 200);
    } catch (e: any) {
      console.error('Erreur chargement leaderboard:', e);
      // Extract useful message from HttpErrorResponse-like object
      let msg = 'Erreur de chargement';
      try {
        if (e?.error && typeof e.error === 'string') msg = e.error;
        else if (e?.error && e.error?.message) msg = e.error.message;
        else if (e?.message) msg = e.message;
        else if (e?.status) msg = `HTTP ${e.status} ${e.statusText || ''}`;
      } catch (ee) { msg = 'Erreur de chargement'; }
      this.leaderboardError = msg;
    } finally {
      this.leaderboardLoading = false;
    }
  }

  isCurrentUser(userId: any): boolean {
    const uid = Number(localStorage.getItem('userId') || '0');
    return Number(userId) === uid;
  }

  openJoinModal() {
    this.showJoinModal = true;
    this.joinCodeInput = '';
    this.joinError = null;
  }

  closeJoinModal() {
    this.showJoinModal = false;
    this.joinCodeInput = '';
    this.joinError = null;
  }

  async joinTeamByCode() {
    if (!this.joinCodeInput || this.joinCodeInput.length !== 4) {
      this.joinError = 'Le code doit contenir 4 chiffres';
      return;
    }

    //const userId = Number(localStorage.getItem('userId') || '2');
    const userId = 3; 
    
    try {
      const equipe = await firstValueFrom(this.equipeService.joinEquipeByCode(this.joinCodeInput, userId));
      console.log('Équipe rejointe:', equipe);
      this.myTeamCode = equipe.teamCode || null;
      this.closeJoinModal();
    } catch (err: any) {
      console.error('Erreur rejoindre équipe:', err);
      this.joinError = err?.error?.message || err?.message || 'Code invalide ou équipe introuvable';
    }
  }

  copyTeamCode() {
    if (this.myTeamCode) {
      navigator.clipboard.writeText(this.myTeamCode).then(() => {
        alert('Code copié : ' + this.myTeamCode);
      });
    }
  }

  // handleRun removed — run is triggered directly from the editor Run button

async runCode(selectedLang: string) {
  // Récupère le code depuis Monaco Editor
  // reset visual validation state at start
  this.validationStatus = 'none';
  this.code = this.editor.getValue();
  monaco.editor.setModelLanguage(
    this.editor.getModel()!,
    selectedLang
  );
  const languageId = this.languageMap[selectedLang];
  if (!languageId) {
    this.codeOutput = 'Langage non supporté';
    return;
  }

  // Headers pour requête JSON
  const headers = new HttpHeaders({
    'Content-Type': 'application/json'
  });

  // URL de ton Judge0 local sur la VM
  const judgeUrl = 'http://192.168.64.26:2358/submissions?base64_encoded=false&wait=true';

  // Récupérer les testcases pour le défi courant
  const defiId = this.question?.id_defi;
  if (!defiId) {
    this.codeOutput = 'Aucun défi sélectionné.';
    return;
  }

  // Vérifier le type de hackathon
  const isTeamHackathon = this.hackathon?.type === 'EQUIPE';

  if (isTeamHackathon) {
    // MODE ÉQUIPE : Exécution simple sans test cases
    console.log('[IDE] Mode ÉQUIPE : exécution sans validation');
    
    const payload = {
      source_code: this.code,
      language_id: languageId,
      stdin: '' // Pas d'input pour le mode équipe
    };

    try {
      const res = await firstValueFrom(this.http.post<any>(judgeUrl, payload, { headers }));
      console.log('[IDE] Judge0 response:', res);

      let output = '';
      if (res.stdout) output = res.stdout.toString();
      else if (res.stderr) output = res.stderr.toString();
      else if (res.compile_output) output = res.compile_output.toString();

      this.codeOutput = output.trim() || 'Aucune sortie';
    } catch (err: any) {
      console.error('Erreur execution Judge0:', err);
      this.codeOutput = 'Erreur lors de l\'exécution';
    }
    
    return; // Sortir ici pour le mode équipe
  }

  // MODE INDIVIDUEL : Validation avec test cases (code existant)
  console.log('[IDE] Mode INDIVIDUEL : validation avec test cases');
  
  let testcases: any[] = [];
  try {
    testcases = await firstValueFrom(this.http.get<any[]>(`http://localhost:8888/api/testcases/defi/${defiId}`));
  } catch (e) {
    console.error('Impossible de charger les testcases:', e);
    this.codeOutput = 'Erreur: impossible de charger les testcases pour ce défi.';
    return;
  }

  if (!testcases || testcases.length === 0) {
    this.codeOutput = 'Aucun testcase défini pour ce défi.';
    return;
  }
  // Exécuter chaque testcase séparément et comparer la sortie
  const compareOutputs = (outStr: string, expStr: string): boolean => {
    const o = (outStr ?? '').replace(/\r/g, '').trim();
    const e = (expStr ?? '').replace(/\r/g, '').trim();
    if (o === e) return true;
    const oTokens = o.split(/\s+/).filter(Boolean);
    const eTokens = e.split(/\s+/).filter(Boolean);
    if (oTokens.length === eTokens.length) {
      for (let i = 0; i < oTokens.length; i++) {
        const at = oTokens[i];
        const bt = eTokens[i];
        const an = Number(at);
        const bn = Number(bt);
        if (!isNaN(an) && !isNaN(bn)) {
          if (an !== bn) return false;
        } else {
          if (at !== bt) return false;
        }
      }
      return true;
    }
    return false;
  };

  let passed = 0;
  const total = testcases.length;
  let lastOutput = '';
  // collect per-test debug messages (input, expected, output, result)
  const debugMessages: string[] = [];
  const results: string[] = [];
  let tcIndex = 1;
  for (const tc of testcases) {
    console.debug('[IDE] Testcase raw:', tc);
    // try multiple possible field names for input and expected (backend may use different names)
    const stdinCandidates = [tc.input_data, tc.inputData, tc.input, tc.stdin, tc.stdin_data];
    const expectedCandidates = [tc.expected_output, tc.expectedOutput, tc.expected, tc.output, tc.expected_result];
    const stdinRaw = stdinCandidates.find(v => v !== undefined && v !== null) ?? '';
    const expectedRaw = expectedCandidates.find(v => v !== undefined && v !== null) ?? '';
    const stdin = (stdinRaw ?? '').toString();
    const expected = (expectedRaw ?? '').toString().trim();
    console.debug('[IDE] Chosen stdin/expected:', { stdin, expected });

    // Prepare payload.source_code. For JavaScript, wrap user's code so we call the detected function
    // with the testcase parameters (ensures each testcase runs with its own input_data)
    let sourceToSend = this.code;
    // function metadata (declared in outer scope of the per-test block)
    let fnName: string | null = null;
    let fnParams: string[] = [];
    let paramsUsedInfo = '';
    if (selectedLang === 'javascript') {
      // try to detect a function name
      fnName = null;
      try {
        const fnMatch = this.code.match(/function\s+([A-Za-z_$][\\w$]*)\s*\(/);
        if (fnMatch && fnMatch[1]) fnName = fnMatch[1];
        else {
          const varMatch = this.code.match(/(?:const|let|var)\s+([A-Za-z_$][\\w$]*)\s*=\s*\(/);
          if (varMatch && varMatch[1]) fnName = varMatch[1];
          else {
            const arrowMatch = this.code.match(/(?:const|let|var)\s+([A-Za-z_$][\\w$]*)\s*=\s*[^=]*=>/);
            if (arrowMatch && arrowMatch[1]) fnName = arrowMatch[1];
          }
        }
      } catch (e) { fnName = null; }

      // if function detected, try to extract its parameter names and check usage in code
      fnParams = [];
      paramsUsedInfo = '';
      if (fnName) {
        try {
          // match function declaration params: function name(a, b) or const name = (a,b)=>
          const paramMatch1 = this.code.match(new RegExp('function\\s+' + fnName + '\\s*\\(([^)]*)\\)'));
          const paramMatch2 = this.code.match(new RegExp('(?:const|let|var)\\s+' + fnName + '\\s*=\\s*\\(?([^)]*)\\)?\\s*=>'));
          const paramMatch3 = this.code.match(new RegExp(fnName + '\\s*=\\s*function\\s*\\(([^)]*)\\)'));
          const rawParams = (paramMatch1 && paramMatch1[1]) || (paramMatch2 && paramMatch2[1]) || (paramMatch3 && paramMatch3[1]) || '';
          fnParams = rawParams.split(',').map(p => p.trim()).filter(Boolean);
          // check if each param name appears in the function body (simple token check)
          const codeBody = this.code;
          const used: string[] = [];
          const unused: string[] = [];
          for (const p of fnParams) {
            const re = new RegExp('\\\b' + p + '\\b');
            if (re.test(codeBody)) used.push(p); else unused.push(p);
          }
          paramsUsedInfo = `Params used: ${used.join(', ') || '<none>'}${unused.length?(' ; unused: '+unused.join(', ')):''}`;
        } catch (e) {
          paramsUsedInfo = 'Params usage check unavailable';
        }
      }

      const inputLiteral = JSON.stringify(stdin);
      if (fnName) {
        // Simple, reliable runner: parse args, call detected function, log result.
        // Always console.log the function result (even if undefined) so stdout is not empty.
        sourceToSend = `${this.code}\n\n// Runner injected by IDE for testcase\n;(async function(){\n  try {\n    const __IDE_ARGS__ = ${inputLiteral}.toString().trim().split(/\\s+/).filter(Boolean).map(x=>{const n=Number(x);return isNaN(n)?x:n});\n    console.debug('[IDE runner] args=', __IDE_ARGS__);\n    const fn = (typeof globalThis !== 'undefined') ? globalThis['${fnName}'] : (typeof window !== 'undefined' ? (window as any)['${fnName}'] : null);\n    if (typeof fn === 'function') {\n      const res = await fn.apply(null, __IDE_ARGS__);\n      console.log(res);\n    } else {\n      console.log('__NO_FUNCTION__');\n    }\n  } catch (e) { console.log('ERROR:' + (e && e.message)); }\n})();`;
      } else {
        // No function detected: send user's code unchanged and provide stdin to Judge0.
        sourceToSend = this.code;
      }
    }

    const payload = {
      source_code: sourceToSend,
      language_id: languageId,
      stdin: (selectedLang === 'javascript' && sourceToSend !== this.code) ? '' : stdin
    };
    // debug: show what we send to Judge0 (truncate source to avoid huge logs)
    try {
      const srcPreview = (sourceToSend || '').toString().slice(0, 1000).replace(/\n/g, '\\n');
      console.debug(`[IDE] Sending to Judge0 (tc ${tcIndex}) payload:`, { stdin: payload.stdin, language_id: languageId, source_preview: srcPreview });
    } catch (e) {
      console.debug('[IDE] Error previewing source code for debug', e);
    }

    try {
      const res = await firstValueFrom(this.http.post<any>(judgeUrl, payload, { headers }));
      console.debug('[IDE] Judge0 raw response for testcase', tcIndex, res);

      // Judge0 retourne stdout, stderr et compile_output
      let output = '';
      if (res.stdout) output = res.stdout.toString();
      else if (res.stderr) output = res.stderr.toString();
      else if (res.compile_output) output = res.compile_output.toString();

      const normalizedOut = output.trim();
      lastOutput = normalizedOut; // keep last testcase output to display

      // robust comparison: exact match OR token-by-token comparison with numeric tolerance
      const compareOutputs = (outStr: string, expStr: string): boolean => {
        const o = (outStr ?? '').replace(/\r/g, '').trim();
        const e = (expStr ?? '').replace(/\r/g, '').trim();
        if (o === e) return true;
        const oTokens = o.split(/\s+/).filter(Boolean);
        const eTokens = e.split(/\s+/).filter(Boolean);
        if (oTokens.length === eTokens.length) {
          for (let i = 0; i < oTokens.length; i++) {
            const at = oTokens[i];
            const bt = eTokens[i];
            const an = Number(at);
            const bn = Number(bt);
            if (!isNaN(an) && !isNaN(bn)) {
              if (an !== bn) return false;
            } else {
              if (at !== bt) return false;
            }
          }
          return true;
        }
        return false;
      };

      const passedTest = compareOutputs(normalizedOut, expected);
      if (passedTest) passed++;

      const resultText = passedTest ? 'OK' : 'FAIL';
      const oTokens = normalizedOut.split(/\s+/).filter(Boolean);
      const eTokens = expected.split(/\s+/).filter(Boolean);
      // only push the user's stdout for UI output (one line per testcase)
      // keep internal debug in browser console only
      results.push(normalizedOut);
      console.debug('[IDE][Testcase debug]', { tc: tcIndex, input: stdin, expected, stdout: normalizedOut, raw: res });
    } catch (err: any) {
      console.error('Erreur execution VM Judge0 pour testcase:', err);
      lastOutput = 'Erreur lors de l\'exécution';
    }

    tcIndex++;
  }

  // After running all testcases, show only user stdout per testcase and set validation status
  this.codeOutput = results.length > 0 ? results.join('\n') : (lastOutput || '');
  this.validationStatus = (passed === total) ? 'success' : 'failure';

  // Send evaluation only if all tests passed
  if (passed === total) {
    const userId = Number(localStorage.getItem('userId') || '1');
    const evalPayload: any = {
      userId: userId,
      defiId: defiId,
      status: 'validé',
      timeTakenSeconds: this.elapsedSeconds
    };
    if (this.hackathonId) evalPayload.hackathonId = this.hackathonId;
    try {
      const evalUrl = 'http://localhost:8888/api/scores/evaluate';
      const evalRes = await firstValueFrom(this.http.post<any>(evalUrl, evalPayload, { headers }));
      if (evalRes) {
        this.codeOutput += `\n\nValidation enregistrée (score id: ${evalRes.id ?? 'n/a'})`;
      }
    } catch (err: any) {
      console.error('Erreur lors de l\'appel à /api/scores/evaluate:', err);
    }
  }
}
}

