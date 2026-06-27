import { Component, OnInit } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs';
import {
  BlogAdminService,
  CommentWithSentiment,
  Post,
  PostComment,
  PostSummary,
  Reaction,
  ReactionType,
  SentimentType,
  TrendingPost,
} from './blog.service';

type BlogTab = 'posts' | 'trending' | 'sentiment';
type SortDirection = 'asc' | 'desc';

interface SortConfig {
  column: string | null;
  direction: SortDirection;
}

@Component({
  selector: 'app-blog-admin',
  standalone: true,
  imports: [CommonModule, FormsModule, DatePipe],
  templateUrl: './blog-admin.component.html',
  styleUrl: './blog-admin.component.scss'
})
export class BlogAdminComponent implements OnInit {
  activeTab: BlogTab = 'posts';

  posts: PostSummary[] = [];
  trendingPosts: TrendingPost[] = [];
  commentsWithSentiment: CommentWithSentiment[] = [];
  selectedPost: Post | null = null;
  selectedPostComments: PostComment[] = [];
  selectedPostReactions: Reaction[] = [];

  loading = false;
  saving = false;
  errorMsg = '';

  modalCreatePost = false;
  modalEditPost = false;
  modalCreateComment = false;
  modalEditComment = false;
  modalViewPost = false;

  createPostModel: { authorId: number; title: string; content: string; imageUrl: string | null } = {
    authorId: 1,
    title: '',
    content: '',
    imageUrl: null
  };
  editPostModel: { title: string; content: string; imageUrl: string | null; removeImage: boolean } = {
    title: '',
    content: '',
    imageUrl: null,
    removeImage: false
  };
  createCommentModel = { authorId: 1, content: '', postId: 0 };
  editCommentModel = { id: 0, content: '' };

  readonly pageSize = 10;
  private readonly maxImageBytes = 5 * 1024 * 1024;
  private readonly allowedImageTypes = ['image/jpeg', 'image/jpg', 'image/png', 'image/webp', 'image/gif'];

  currentPage: Record<BlogTab, number> = {
    posts: 1,
    trending: 1,
    sentiment: 1,
  };

  sortConfig: Record<BlogTab, SortConfig> = {
    posts: { column: null, direction: 'asc' },
    trending: { column: null, direction: 'asc' },
    sentiment: { column: null, direction: 'asc' },
  };

  private readonly sentimentOrder: Record<SentimentType, number> = {
    NEGATIVE: 1,
    NEUTRAL: 2,
    POSITIVE: 3,
  };

  readonly reactionEmojis: Record<ReactionType, string> = {
    LIKE: 'Like',
    LOVE: 'Love',
    CELEBRATE: 'Celebrate',
    SUPPORT: 'Support'
  };

  get totalPosts(): number { return this.posts.length; }
  get totalComments(): number { return this.posts.reduce((s, p) => s + p.commentsCount, 0); }
  get totalReactions(): number { return this.posts.reduce((s, p) => s + p.reactionsCount, 0); }
  get positiveCount(): number { return this.commentsWithSentiment.filter(c => c.sentiment === 'POSITIVE').length; }
  get negativeCount(): number { return this.commentsWithSentiment.filter(c => c.sentiment === 'NEGATIVE').length; }

  get paginatedPosts(): PostSummary[] {
    return this.paginate(this.sortedPosts, 'posts');
  }

  get paginatedTrendingPosts(): TrendingPost[] {
    return this.paginate(this.sortedTrendingPosts, 'trending');
  }

  get paginatedSentimentRows(): CommentWithSentiment[] {
    return this.paginate(this.sortedSentimentRows, 'sentiment');
  }

  get postsTotalPages(): number {
    return this.getTotalPages('posts');
  }

  get trendingTotalPages(): number {
    return this.getTotalPages('trending');
  }

  get sentimentTotalPages(): number {
    return this.getTotalPages('sentiment');
  }

  constructor(private readonly blogService: BlogAdminService) {}

  ngOnInit(): void {
    this.loadPosts();
    this.loadTrending();
    this.loadSentiment();
  }

  openCreatePostModal(): void {
    this.resetCreatePostModel();
    this.modalCreatePost = true;
  }

  closeCreatePostModal(): void {
    this.modalCreatePost = false;
    this.resetCreatePostModel();
  }

  closeEditPostModal(): void {
    this.modalEditPost = false;
    this.resetEditPostModel();
    this.selectedPost = null;
  }

  loadPosts(): void {
    this.loading = true;
    this.blogService.getAllPosts()
      .pipe(finalize(() => this.loading = false))
      .subscribe({
        next: (data) => {
          this.posts = data || [];
          this.currentPage.posts = 1;
        },
        error: (err) => {
          this.loading = false;
          if (err?.status !== 0) {
            this.errorMsg = err?.error?.message || 'Failed to load posts';
          }
          this.posts = this.posts.length ? this.posts : [];
          this.currentPage.posts = 1;
        }
      });
  }

  loadTrending(): void {
    this.blogService.getTrendingPosts(1000).subscribe({
      next: (data) => {
        this.trendingPosts = data || [];
        this.currentPage.trending = 1;
      },
      error: () => {
        this.trendingPosts = [];
        this.currentPage.trending = 1;
      }
    });
  }

  loadSentiment(): void {
    this.blogService.getAllCommentsWithSentiment().subscribe({
      next: (data) => {
        this.commentsWithSentiment = data || [];
        this.currentPage.sentiment = 1;
      },
      error: () => {
        this.commentsWithSentiment = [];
        this.currentPage.sentiment = 1;
      }
    });
  }

  toggleSort(tab: BlogTab, column: string): void {
    const current = this.sortConfig[tab];

    if (current.column === column) {
      current.direction = current.direction === 'asc' ? 'desc' : 'asc';
    } else {
      current.column = column;
      current.direction = 'asc';
    }

    this.currentPage[tab] = 1;
  }

  getSortIcon(tab: BlogTab, column: string): string {
    const config = this.sortConfig[tab];
    if (config.column !== column) {
      return 'fas fa-sort';
    }

    return config.direction === 'asc' ? 'fas fa-sort-up' : 'fas fa-sort-down';
  }

  nextPage(tab: BlogTab): void {
    const total = this.getTotalPages(tab);
    if (this.currentPage[tab] < total) {
      this.currentPage[tab] += 1;
    }
  }

  previousPage(tab: BlogTab): void {
    if (this.currentPage[tab] > 1) {
      this.currentPage[tab] -= 1;
    }
  }

  getTrendingRank(localIndex: number): number {
    return (this.currentPage.trending - 1) * this.pageSize + localIndex + 1;
  }

  onCreateImageSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files && input.files.length ? input.files[0] : null;
    if (!file) return;

    const validationError = this.validateImageFile(file);
    if (validationError) {
      this.errorMsg = validationError;
      input.value = '';
      return;
    }

    this.readFileAsDataUrl(file)
      .then((imageData) => {
        this.createPostModel.imageUrl = imageData;
      })
      .catch(() => {
        this.errorMsg = 'Could not read selected image.';
      })
      .finally(() => {
        input.value = '';
      });
  }

  onEditImageSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files && input.files.length ? input.files[0] : null;
    if (!file) return;

    const validationError = this.validateImageFile(file);
    if (validationError) {
      this.errorMsg = validationError;
      input.value = '';
      return;
    }

    this.readFileAsDataUrl(file)
      .then((imageData) => {
        this.editPostModel.imageUrl = imageData;
        this.editPostModel.removeImage = false;
      })
      .catch(() => {
        this.errorMsg = 'Could not read selected image.';
      })
      .finally(() => {
        input.value = '';
      });
  }

  clearCreateImage(): void {
    this.createPostModel.imageUrl = null;
  }

  clearEditImage(): void {
    this.editPostModel.imageUrl = null;
    this.editPostModel.removeImage = true;
  }

  createPost(): void {
    const content = this.createPostModel.content.trim();
    if (content.length < 3) {
      this.errorMsg = 'Post content must be at least 3 characters.';
      return;
    }
    this.saving = true;
    const title = this.toNullableTitle(this.createPostModel.title);

    const optimisticPost: PostSummary = {
      id: Date.now(),
      authorId: this.createPostModel.authorId,
      title,
      content,
      imageUrl: this.createPostModel.imageUrl,
      createdAt: new Date().toISOString(),
      updatedAt: new Date().toISOString(),
      commentsCount: 0,
      reactionsCount: 0
    };

    this.blogService.createPost({
      authorId: this.createPostModel.authorId,
      title,
      content,
      imageUrl: this.createPostModel.imageUrl
    }).pipe(finalize(() => this.saving = false))
      .subscribe({
        next: (created) => {
          this.closeCreatePostModal();
          const real: PostSummary = { ...created, commentsCount: 0, reactionsCount: 0 };
          this.posts = [real, ...this.posts];
          this.currentPage.posts = 1;
          setTimeout(() => { this.loadPosts(); this.loadTrending(); }, 600);
        },
        error: (err) => {
          if (err?.status === 0 || err?.status === 201 || err?.status === 200) {
            this.closeCreatePostModal();
            this.posts = [optimisticPost, ...this.posts];
            this.currentPage.posts = 1;
            setTimeout(() => { this.loadPosts(); this.loadTrending(); }, 1000);
          } else {
            this.errorMsg = err?.error?.message || 'Failed to create post';
          }
        }
      });
  }

  openEditPost(post: PostSummary): void {
    this.selectedPost = { id: post.id } as Post;
    this.editPostModel.title = post.title ?? '';
    this.editPostModel.content = post.content;
    this.editPostModel.imageUrl = post.imageUrl ?? null;
    this.editPostModel.removeImage = false;
    this.modalEditPost = true;
  }

  updatePost(): void {
    const content = this.editPostModel.content.trim();
    if (!this.selectedPost) return;
    if (content.length < 3) {
      this.errorMsg = 'Post content must be at least 3 characters.';
      return;
    }
    this.loading = true;
    const id = this.selectedPost.id;
    const title = this.toNullableTitle(this.editPostModel.title);
    const payload = {
      title,
      content,
      imageUrl: this.editPostModel.imageUrl,
      removeImage: this.editPostModel.removeImage
    };
    this.blogService.updatePost(id, payload)
      .pipe(finalize(() => this.loading = false))
      .subscribe({
        next: () => {
          const nextImage = this.editPostModel.removeImage ? null : this.editPostModel.imageUrl;
          this.posts = this.posts.map(p => p.id === id ? {
            ...p,
            title,
            content,
            imageUrl: nextImage
          } : p);
          this.closeEditPostModal();
          setTimeout(() => this.loadPosts(), 600);
        },
        error: (err) => {
          if (err?.status === 0 || err?.status === 200 || err?.status === 204) {
            const nextImage = this.editPostModel.removeImage ? null : this.editPostModel.imageUrl;
            this.posts = this.posts.map(p => p.id === id ? {
              ...p,
              title,
              content,
              imageUrl: nextImage
            } : p);
            this.closeEditPostModal();
            setTimeout(() => this.loadPosts(), 600);
          } else {
            this.errorMsg = err?.error?.message || 'Failed to update post';
          }
        }
      });
  }

  deletePost(id: number): void {
    if (!confirm('Delete this post and all its comments/reactions?')) return;
    this.blogService.deletePost(id).subscribe({
      next: () => {
        this.posts = this.posts.filter(p => p.id !== id);
        this.ensurePageWithinBounds('posts');
        this.loadTrending();
        this.loadSentiment();
      },
      error: (err) => {
        if (err?.status === 0 || err?.status === 200 || err?.status === 204) {
          this.posts = this.posts.filter(p => p.id !== id);
          this.ensurePageWithinBounds('posts');
          this.loadTrending();
          this.loadSentiment();
        } else {
          this.errorMsg = err?.error?.message || 'Failed to delete post';
        }
      }
    });
  }

  viewPost(postOrId: PostSummary | number): void {
    const postId = typeof postOrId === 'number' ? postOrId : postOrId.id;
    this.loading = true;
    this.blogService.getPostById(postId)
      .pipe(finalize(() => this.loading = false))
      .subscribe({
        next: (p) => {
          this.selectedPost = p;
          this.selectedPostComments = p.comments || [];
          this.selectedPostReactions = p.reactions || [];
          this.modalViewPost = true;
        },
        error: (err) => this.errorMsg = err?.error?.message || 'Failed to load post'
      });
  }

  openCreateComment(postId: number): void {
    this.createCommentModel = { authorId: 1, content: '', postId };
    this.modalCreateComment = true;
  }

  createComment(): void {
    if (!this.createCommentModel.content.trim()) return;
    this.loading = true;
    this.blogService.createComment(this.createCommentModel)
      .pipe(finalize(() => this.loading = false))
      .subscribe({
        next: () => {
          this.modalCreateComment = false;
          this.createCommentModel.content = '';
          this.loadSentiment();
          if (this.selectedPost) this.viewPost(this.selectedPost.id);
        },
        error: (err) => {
          if (err?.status === 0 || err?.status === 201 || err?.status === 200) {
            this.modalCreateComment = false;
            this.createCommentModel.content = '';
            this.loadSentiment();
            if (this.selectedPost) this.viewPost(this.selectedPost.id);
          } else {
            this.errorMsg = err?.error?.message || 'Failed to create comment';
          }
        }
      });
  }

  openEditComment(comment: PostComment): void {
    this.editCommentModel = { id: comment.id, content: comment.content };
    this.modalEditComment = true;
  }

  updateComment(): void {
    if (!this.editCommentModel.content.trim()) return;
    this.loading = true;
    const id = this.editCommentModel.id;
    const content = this.editCommentModel.content.trim();
    this.blogService.updateComment(id, content)
      .pipe(finalize(() => this.loading = false))
      .subscribe({
        next: () => {
          this.modalEditComment = false;
          this.selectedPostComments = this.selectedPostComments.map(c => c.id === id ? { ...c, content } : c);
          this.commentsWithSentiment = this.commentsWithSentiment.map(c => c.id === id ? { ...c, content } : c);
          this.ensurePageWithinBounds('sentiment');
          this.loadSentiment();
        },
        error: (err) => {
          if (err?.status === 0 || err?.status === 200 || err?.status === 204) {
            this.modalEditComment = false;
            this.selectedPostComments = this.selectedPostComments.map(c => c.id === id ? { ...c, content } : c);
            this.commentsWithSentiment = this.commentsWithSentiment.map(c => c.id === id ? { ...c, content } : c);
            this.ensurePageWithinBounds('sentiment');
            this.loadSentiment();
          } else {
            this.errorMsg = err?.error?.message || 'Failed to update comment';
          }
        }
      });
  }

  deleteComment(commentId: number): void {
    if (!confirm('Delete this comment?')) return;
    this.blogService.deleteComment(commentId).subscribe({
      next: () => {
        this.selectedPostComments = this.selectedPostComments.filter(c => c.id !== commentId);
        this.commentsWithSentiment = this.commentsWithSentiment.filter(c => c.id !== commentId);
        this.ensurePageWithinBounds('sentiment');
        this.loadSentiment();
      },
      error: (err) => {
        if (err?.status === 0 || err?.status === 200 || err?.status === 204) {
          this.selectedPostComments = this.selectedPostComments.filter(c => c.id !== commentId);
          this.commentsWithSentiment = this.commentsWithSentiment.filter(c => c.id !== commentId);
          this.ensurePageWithinBounds('sentiment');
          this.loadSentiment();
        } else {
          this.errorMsg = err?.error?.message || 'Failed to delete comment';
        }
      }
    });
  }

  deleteReaction(postId: number, userId: number): void {
    if (!confirm('Delete this reaction?')) return;
    this.blogService.deleteReaction(postId, userId).subscribe({
      next: () => {
        this.selectedPostReactions = this.selectedPostReactions.filter(r => r.userId !== userId);
        this.posts = this.posts.map(p => p.id === postId ? { ...p, reactionsCount: Math.max(0, p.reactionsCount - 1) } : p);
      },
      error: (err) => {
        if (err?.status === 0 || err?.status === 200 || err?.status === 204) {
          this.selectedPostReactions = this.selectedPostReactions.filter(r => r.userId !== userId);
          this.posts = this.posts.map(p => p.id === postId ? { ...p, reactionsCount: Math.max(0, p.reactionsCount - 1) } : p);
        } else {
          this.errorMsg = err?.error?.message || 'Failed to delete reaction';
        }
      }
    });
  }

  sentimentClass(s: SentimentType): string {
    if (s === 'POSITIVE') return 'pill-positive';
    if (s === 'NEGATIVE') return 'pill-negative';
    return 'pill-neutral';
  }

  sentimentIcon(s: SentimentType): string {
    if (s === 'POSITIVE') return '+';
    if (s === 'NEGATIVE') return '-';
    return '=';
  }

  closeViewPost(): void {
    this.modalViewPost = false;
    this.selectedPost = null;
    this.selectedPostComments = [];
    this.selectedPostReactions = [];
  }

  getPostTitle(postId: number): string {
    const post = this.posts.find(item => item.id === postId);
    if (!post) return 'Open post';

    const title = post.title?.trim();
    if (title) return title;

    const content = post.content.trim();
    if (!content) return 'Untitled';

    return content.length > 40 ? `${content.slice(0, 37)}...` : content;
  }

  private get sortedPosts(): PostSummary[] {
    return this.sortCollection(this.posts, 'posts');
  }

  private get sortedTrendingPosts(): TrendingPost[] {
    return this.sortCollection(this.trendingPosts, 'trending');
  }

  private get sortedSentimentRows(): CommentWithSentiment[] {
    return this.sortCollection(this.commentsWithSentiment, 'sentiment');
  }

  private sortCollection<T>(items: T[], tab: BlogTab): T[] {
    const { column, direction } = this.sortConfig[tab];
    if (!column) {
      return [...items];
    }

    const multiplier = direction === 'asc' ? 1 : -1;

    return [...items].sort((a, b) => {
      const aValue = this.getColumnValue(a as any, tab, column);
      const bValue = this.getColumnValue(b as any, tab, column);
      return this.compareValues(aValue, bValue) * multiplier;
    });
  }

  private getColumnValue(item: any, tab: BlogTab, column: string): unknown {
    if (tab === 'sentiment' && column === 'sentiment') {
      return this.sentimentOrder[item.sentiment as SentimentType] ?? 0;
    }

    if (tab === 'sentiment' && column === 'postId') {
      return this.getPostTitle(item.postId);
    }

    if (tab === 'trending' && column === 'rank') {
      return item.trendingScore;
    }

    if (column === 'createdAt' || column === 'updatedAt') {
      return this.toTimestamp(item[column]);
    }

    return item[column];
  }

  private compareValues(a: unknown, b: unknown): number {
    if (a === b) return 0;
    if (a === null || a === undefined) return 1;
    if (b === null || b === undefined) return -1;

    if (typeof a === 'number' && typeof b === 'number') {
      return a - b;
    }

    return String(a).localeCompare(String(b), undefined, {
      sensitivity: 'base',
      numeric: true,
    });
  }

  private paginate<T>(items: T[], tab: BlogTab): T[] {
    const totalPages = Math.max(1, Math.ceil(items.length / this.pageSize));
    const page = Math.max(1, Math.min(this.currentPage[tab], totalPages));
    const start = (page - 1) * this.pageSize;
    return items.slice(start, start + this.pageSize);
  }

  private toTimestamp(value: unknown): number {
    if (!value) return 0;
    const timestamp = Date.parse(String(value));
    return Number.isNaN(timestamp) ? 0 : timestamp;
  }

  private getTotalPages(tab: BlogTab): number {
    const count = this.getSortedLength(tab);
    return Math.max(1, Math.ceil(count / this.pageSize));
  }

  private getSortedLength(tab: BlogTab): number {
    if (tab === 'posts') return this.sortedPosts.length;
    if (tab === 'trending') return this.sortedTrendingPosts.length;
    return this.sortedSentimentRows.length;
  }

  private ensurePageWithinBounds(tab: BlogTab): void {
    const totalPages = this.getTotalPages(tab);
    if (this.currentPage[tab] > totalPages) {
      this.currentPage[tab] = totalPages;
    }
    if (this.currentPage[tab] < 1) {
      this.currentPage[tab] = 1;
    }
  }

  private resetCreatePostModel(): void {
    this.createPostModel.title = '';
    this.createPostModel.content = '';
    this.createPostModel.imageUrl = null;
  }

  private resetEditPostModel(): void {
    this.editPostModel.title = '';
    this.editPostModel.content = '';
    this.editPostModel.imageUrl = null;
    this.editPostModel.removeImage = false;
  }

  private validateImageFile(file: File): string | null {
    if (!this.allowedImageTypes.includes(file.type.toLowerCase())) {
      return 'Only JPG, PNG, WEBP or GIF images are allowed.';
    }
    if (file.size > this.maxImageBytes) {
      return 'Image size cannot exceed 5 MB.';
    }
    return null;
  }

  private readFileAsDataUrl(file: File): Promise<string> {
    return new Promise((resolve, reject) => {
      const reader = new FileReader();
      reader.onload = () => resolve(String(reader.result || ''));
      reader.onerror = () => reject(new Error('Read failed'));
      reader.readAsDataURL(file);
    });
  }

  private toNullableTitle(value: string): string | null {
    const trimmed = value.trim();
    return trimmed ? trimmed : null;
  }
}
