import { Injectable } from '@angular/core';
import { Observable, of } from 'rxjs';
import { delay } from 'rxjs/operators';

export interface Course {
  id: number;
  title: string;
  description: string;
  instructor: string;
  duration: string;
  level: 'Débutant' | 'Intermédiaire' | 'Avancé';
  rating: number;
  studentsCount: number;
  price: number;
  imageUrl: string;
  category: string;
  tags: string[];
}

@Injectable({
  providedIn: 'root'
})
export class CourseService {
  private mockCourses: Course[] = [
    {
      id: 1,
      title: 'Développement Web Full Stack',
      description: 'Maîtrisez HTML, CSS, JavaScript, Angular, Node.js et plus',
      instructor: 'Jean Dupont',
      duration: '6 mois',
      level: 'Intermédiaire',
      rating: 4.8,
      studentsCount: 1234,
      price: 299,
      imageUrl: 'https://images.unsplash.com/photo-1498050108023-c5249f4df085',
      category: 'Développement',
      tags: ['Angular', 'Node.js', 'MongoDB']
    },
    {
      id: 2,
      title: 'Data Science et Machine Learning',
      description: 'Apprenez le machine learning avec Python et TensorFlow',
      instructor: 'Marie Martin',
      duration: '4 mois',
      level: 'Intermédiaire',
      rating: 4.9,
      studentsCount: 892,
      price: 349,
      imageUrl: 'https://images.unsplash.com/photo-1551288049-bebda4e38f71',
      category: 'Data Science',
      tags: ['Python', 'TensorFlow', 'IA']
    },
    {
      id: 3,
      title: 'UI/UX Design',
      description: 'Créez des interfaces utilisateur exceptionnelles',
      instructor: 'Sophie Bernard',
      duration: '3 mois',
      level: 'Débutant',
      rating: 4.7,
      studentsCount: 567,
      price: 199,
      imageUrl: 'https://images.unsplash.com/photo-1561070791-2526d30994b5',
      category: 'Design',
      tags: ['Figma', 'Adobe XD', 'Design Thinking']
    }
  ];

  getCourses(): Observable<Course[]> {
    return of(this.mockCourses).pipe(delay(500));
  }

  getCourseById(id: number): Observable<Course | undefined> {
    const course = this.mockCourses.find(c => c.id === id);
    return of(course).pipe(delay(300));
  }

  searchCourses(query: string): Observable<Course[]> {
    const filtered = this.mockCourses.filter(course => 
      course.title.toLowerCase().includes(query.toLowerCase()) ||
      course.description.toLowerCase().includes(query.toLowerCase()) ||
      course.tags.some(tag => tag.toLowerCase().includes(query.toLowerCase()))
    );
    return of(filtered).pipe(delay(300));
  }
}
