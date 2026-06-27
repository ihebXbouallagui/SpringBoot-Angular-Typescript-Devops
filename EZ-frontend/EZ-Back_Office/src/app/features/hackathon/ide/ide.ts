import { Component, AfterViewInit, ElementRef, ViewChild } from '@angular/core';
import * as monaco from 'monaco-editor';
import { Buttons } from '../buttons/buttons';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-ide',
  standalone: true,
  imports: [Buttons, CommonModule],
  templateUrl: './ide.html',
  styleUrls: ['./ide.css'],
})
export class IdeComponent implements AfterViewInit {
  @ViewChild('editorContainer', { static: true }) editorContainer!: ElementRef;

  editor!: monaco.editor.IStandaloneCodeEditor;
  codeOutput: string = '';
  code: string = '';
  // Placeholder question object used by the template
  question: any = {
    title: 'Titre du problème',
    description: 'Description du problème...',
    example: '',
    constraints: []
  };
  languageMap: any = {
  java: 62,
  python: 71,
  cpp: 54,
  javascript: 63
};

  constructor(private http: HttpClient) {}

  ngAfterViewInit() {
    this.editor = monaco.editor.create(this.editorContainer.nativeElement, {
      value: `console.log('Hello Monaco!');`,
      language: 'javascript', // tu peux changer le langage
      theme: 'vs-dark',
      automaticLayout: true
    });
  }

  getCode() {
    this.code = this.editor.getValue();
    this.codeOutput = `Code récupéré :\n${this.code}`;
  }

runCode(selectedLang: string) {
  // Récupère le code depuis Monaco Editor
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
const payload = {
  source_code: this.code,
  language_id: languageId,
  stdin: ''
};

  // Headers pour requête JSON
  const headers = new HttpHeaders({
    'Content-Type': 'application/json'
  });

  // URL de ton Judge0 local sur la VM
  const url = 'http://192.168.64.26:2358/submissions?base64_encoded=false&wait=true';

  // Envoi du code à la VM
  this.http.post<any>(url, payload, { headers })
    .subscribe({
      next: res => {
        // Judge0 retourne stdout, stderr et compile_output
        if (res.stdout) {
          this.codeOutput = res.stdout;
        } else if (res.stderr) {
          this.codeOutput = `Erreur d'exécution:\n${res.stderr}`;
        } else if (res.compile_output) {
          this.codeOutput = `Erreur de compilation:\n${res.compile_output}`;
        } else {
          this.codeOutput = 'Aucune sortie.';
        }
      },
      error: err => {
        console.error('Erreur execution VM Judge0:', err);
        this.codeOutput = 'Erreur lors de l\'exécution sur la VM';
      }
    });
}
}
