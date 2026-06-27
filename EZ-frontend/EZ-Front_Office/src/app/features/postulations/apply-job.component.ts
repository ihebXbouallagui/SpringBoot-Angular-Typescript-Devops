import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { JobsService, JobOffer } from '../jobs/jobs.service';
import { PostulationService } from './postulation.service';
import jsPDF from 'jspdf';

@Component({
  selector: 'app-apply-job',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './apply-job.component.html',
  styleUrl: './apply-job.component.scss'
})
export class ApplyJobComponent implements OnInit {
  postulationForm!: FormGroup;
  cvForm!: FormGroup;
  job: JobOffer | null = null;
  loading: boolean = true;
  submitting: boolean = false;
  showCvModal: boolean = false;
  cvMode: 'upload' | 'create' = 'upload';

  constructor(
    private fb: FormBuilder,
    private route: ActivatedRoute,
    private router: Router,
    private jobsService: JobsService,
    private postulationService: PostulationService
  ) {}

  ngOnInit(): void {
    const jobId = this.route.snapshot.paramMap.get('id');
    
    this.postulationForm = this.fb.group({
      nameEtudiantP: ['', [Validators.required, Validators.minLength(3)]],
      cvEtudiantP: ['', [Validators.required]],
      coverLetterP: ['', [Validators.required, Validators.minLength(50), Validators.maxLength(1000)]]
    });

    this.cvForm = this.fb.group({
      fullName: ['', [Validators.required, Validators.minLength(3)]],
      email: ['', [Validators.required, Validators.email]],
      phone: ['', [Validators.required, Validators.pattern(/^[0-9]{8,}$/)]],
      address: ['', Validators.required],
      education: ['', [Validators.required, Validators.minLength(10)]],
      experience: ['', [Validators.required, Validators.minLength(10)]],
      skills: ['', [Validators.required, Validators.minLength(10)]],
      languages: ['', Validators.required]
    });

    if (jobId) {
      this.loadJobDetail(+jobId);
    }
  }

  loadJobDetail(id: number): void {
    this.loading = true;
    this.jobsService.getJobById(id).subscribe({
      next: (data) => {
        this.job = data;
        this.loading = false;
      },
      error: (err) => {
        console.error('Erreur lors du chargement de l\'offre', err);
        this.loading = false;
        this.router.navigate(['/jobs']);
      }
    });
  }

  get f() {
    return this.postulationForm.controls;
  }

  onSubmit(): void {
    Object.keys(this.postulationForm.controls).forEach(key => {
      this.postulationForm.get(key)?.markAsTouched();
    });

    if (this.postulationForm.valid && this.job?.idJoboffer) {
      this.submitting = true;
      
      const postulation = {
        ...this.postulationForm.value,
        jobOfferId: this.job.idJoboffer
      };

      this.postulationService.addPostulation(postulation).subscribe({
        next: (response) => {
          alert('Votre candidature a été envoyée avec succès!');
          this.router.navigate(['/jobs']);
        },
        error: (err) => {
          console.error('Erreur lors de l\'envoi de la candidature', err);
          alert('Erreur lors de l\'envoi de la candidature');
          this.submitting = false;
        }
      });
    }
  }

  goBack(): void {
    this.router.navigate(['/jobs']);
  }

  openCvModal(): void {
    this.showCvModal = true;
    this.cvMode = 'create';
  }

  closeCvModal(): void {
    this.showCvModal = false;
    this.cvForm.reset();
  }

  switchToCvUpload(): void {
    this.cvMode = 'upload';
  }

  switchToCvCreate(): void {
    this.cvMode = 'create';
  }

  get cvf() {
    return this.cvForm.controls;
  }

  adaptCvToJob(): void {
    if (!this.job) return;

    const jobTitle = this.job.nameJoboffer || '';
    const jobDescription = this.job.descriptionOffer || '';
    const jobSkills = this.job.skillsOffer || '';
    const companyName = this.job.company?.nameCompany || '';

    // Suggestions intelligentes basées sur l'offre
    const suggestedExperience = this.generateExperienceSuggestion(jobTitle, companyName);
    const suggestedSkills = this.generateSkillsSuggestion(jobSkills, jobDescription);
    const suggestedEducation = this.generateEducationSuggestion(jobTitle);

    // Pré-remplir le formulaire avec des suggestions
    this.cvForm.patchValue({
      experience: suggestedExperience,
      skills: suggestedSkills,
      education: suggestedEducation
    });

    alert('✨ Le CV a été adapté à l\'offre! Personnalisez les informations suggérées selon votre profil.');
  }

  generateExperienceSuggestion(jobTitle: string, companyName: string): string {
    const experiences = [
      `Développeur ${jobTitle} - [Nom de votre entreprise] (2022-2024)`,
      `- Développement et maintenance d'applications`,
      `- Collaboration avec l'équipe technique`,
      `- Participation aux revues de code et amélioration continue`,
      ``,
      `Stage ${jobTitle} - [Entreprise] (2021-2022)`,
      `- Apprentissage des technologies modernes`,
      `- Contribution aux projets de l'équipe`
    ];
    return experiences.join('\n');
  }

  generateSkillsSuggestion(jobSkills: string, jobDescription: string): string {
    const allText = `${jobSkills} ${jobDescription}`.toLowerCase();
    const detectedSkills: string[] = [];

    // Détection des compétences techniques courantes
    const skillsMap: { [key: string]: string[] } = {
      'Frontend': ['Angular', 'React', 'Vue.js', 'TypeScript', 'JavaScript', 'HTML5', 'CSS3', 'Tailwind'],
      'Backend': ['Node.js', 'Spring Boot', 'Java', 'Python', 'Express.js', 'REST API'],
      'Database': ['MongoDB', 'MySQL', 'PostgreSQL', 'Redis'],
      'DevOps': ['Docker', 'Git', 'CI/CD', 'Jenkins', 'Kubernetes'],
      'Mobile': ['React Native', 'Flutter', 'Android', 'iOS'],
      'Cloud': ['AWS', 'Azure', 'Google Cloud']
    };

    Object.entries(skillsMap).forEach(([category, skills]) => {
      const matchedSkills = skills.filter(skill => 
        allText.includes(skill.toLowerCase())
      );
      if (matchedSkills.length > 0) {
        detectedSkills.push(`${category}: ${matchedSkills.join(', ')}`);
      }
    });

    if (detectedSkills.length === 0) {
      return 'JavaScript, TypeScript, HTML5, CSS3, Git, Agile/Scrum';
    }

    return detectedSkills.join('\n');
  }

  generateEducationSuggestion(jobTitle: string): string {
    const isEngineer = jobTitle.toLowerCase().includes('ingénieur') || 
                       jobTitle.toLowerCase().includes('engineer');
    
    if (isEngineer) {
      return `Diplôme d'Ingénieur en Informatique - [Nom de votre école] (2019-2024)
- Spécialisation en développement logiciel
- Projet de fin d'études: [Titre de votre projet]

Baccalauréat Sciences - [Lycée] (2019)
- Mention: [Votre mention]`;
    }

    return `Licence en Informatique - [Nom de votre université] (2020-2023)
- Spécialisation en développement web
- Projet académique: [Titre de votre projet]

Baccalauréat Sciences - [Lycée] (2020)
- Mention: [Votre mention]`;
  }

  generateCV(): void {
    Object.keys(this.cvForm.controls).forEach(key => {
      this.cvForm.get(key)?.markAsTouched();
    });

    if (this.cvForm.valid) {
      const formData = this.cvForm.value;
      const doc = new jsPDF();

      // Header avec nom
      doc.setFontSize(24);
      doc.setTextColor(41, 128, 185);
      doc.text(formData.fullName, 105, 20, { align: 'center' });

      // Informations de contact
      doc.setFontSize(10);
      doc.setTextColor(0, 0, 0);
      doc.text(`Email: ${formData.email} | Tel: ${formData.phone}`, 105, 30, { align: 'center' });
      doc.text(`Adresse: ${formData.address}`, 105, 36, { align: 'center' });

      // Ligne de séparation
      doc.setDrawColor(41, 128, 185);
      doc.setLineWidth(0.5);
      doc.line(20, 42, 190, 42);

      let yPosition = 52;

      // Formation
      doc.setFontSize(14);
      doc.setTextColor(41, 128, 185);
      doc.text('FORMATION', 20, yPosition);
      yPosition += 8;
      doc.setFontSize(10);
      doc.setTextColor(0, 0, 0);
      const educationLines = doc.splitTextToSize(formData.education, 170);
      doc.text(educationLines, 20, yPosition);
      yPosition += educationLines.length * 6 + 8;

      // Expérience
      doc.setFontSize(14);
      doc.setTextColor(41, 128, 185);
      doc.text('EXPÉRIENCE PROFESSIONNELLE', 20, yPosition);
      yPosition += 8;
      doc.setFontSize(10);
      doc.setTextColor(0, 0, 0);
      const experienceLines = doc.splitTextToSize(formData.experience, 170);
      doc.text(experienceLines, 20, yPosition);
      yPosition += experienceLines.length * 6 + 8;

      // Compétences
      doc.setFontSize(14);
      doc.setTextColor(41, 128, 185);
      doc.text('COMPÉTENCES', 20, yPosition);
      yPosition += 8;
      doc.setFontSize(10);
      doc.setTextColor(0, 0, 0);
      const skillsLines = doc.splitTextToSize(formData.skills, 170);
      doc.text(skillsLines, 20, yPosition);
      yPosition += skillsLines.length * 6 + 8;

      // Langues
      doc.setFontSize(14);
      doc.setTextColor(41, 128, 185);
      doc.text('LANGUES', 20, yPosition);
      yPosition += 8;
      doc.setFontSize(10);
      doc.setTextColor(0, 0, 0);
      doc.text(formData.languages, 20, yPosition);

      // Sauvegarder le PDF
      const fileName = `CV_${formData.fullName.replace(/\s+/g, '_')}.pdf`;
      doc.save(fileName);

      // Mettre à jour le formulaire de postulation avec un lien fictif
      const cvUrl = `generated://${fileName}`;
      this.postulationForm.patchValue({
        nameEtudiantP: formData.fullName,
        cvEtudiantP: cvUrl
      });

      alert('CV généré avec succès! Le fichier a été téléchargé.');
      this.closeCvModal();
    }
  }
}
