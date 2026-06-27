import { Component, OnInit } from '@angular/core';
import { CommonModule, DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { finalize } from 'rxjs';
import {
  BlogService,
  Post,
  PostSummary,
  PostComment,
  TrendingPost,
  Reaction,
  ReactionType
} from '../../core/services/blog.service';

@Component({
  selector: 'app-blog-posts',
  standalone: true,
  imports: [CommonModule, FormsModule, DatePipe],
  templateUrl: './blog-posts.component.html',
  styleUrl: './blog-posts.component.scss'
})
export class BlogPostsComponent implements OnInit {
  readonly currentUserId = 1;

  // state
  posts: PostSummary[] = [];
  trendingPosts: TrendingPost[] = [];
  selectedPost: Post | null = null;

  loading = false;
  saving = false;
  errorMsg = '';
  activeTab: 'all' | 'trending' = 'all';

  // modals
  modalCreate = false;
  modalDetails = false;

  // forms
  createModel: { content: string; title: string; imageUrl: string | null } = { content: '', title: '', imageUrl: null };
  commentModel = { content: '' };
  submitted = false;
  commentSubmitted = false;
  private readonly maxImageBytes = 5 * 1024 * 1024;
  private readonly allowedImageTypes = ['image/jpeg', 'image/jpg', 'image/png', 'image/webp', 'image/gif'];

  // reactions (must match backend enum)
  readonly reactionTypes: ReactionType[] = ['LIKE', 'LOVE', 'CELEBRATE', 'SUPPORT'];
  readonly reactionEmojis: Record<ReactionType, string> = {
    LIKE: '\u{1F44D}',
    LOVE: '\u2764\uFE0F',
    CELEBRATE: '\u{1F389}',
    SUPPORT: '\u{1F91D}'
  };

  // track user reaction per post
  userReactions: Record<number, ReactionType> = {};
  hoveredPost: number | null = null;
  private postHoverTimeout: ReturnType<typeof setTimeout> | null = null;

  // comment reactions
  commentReactions: Record<number, Partial<Record<ReactionType, number>>> = {};
  commentUserReactions: Record<number, ReactionType> = {};
  hoveredComment: number | null = null;
  private commentHoverTimeout: ReturnType<typeof setTimeout> | null = null;

  constructor(private blogService: BlogService) {}

  ngOnInit(): void {
    this.loadPosts();
    this.loadTrending();
  }

  openCreateModal(): void {
    this.submitted = false;
    this.resetCreateModel();
    this.modalCreate = true;
  }

  closeCreateModal(): void {
    this.modalCreate = false;
    this.submitted = false;
    this.resetCreateModel();
  }

  loadPosts(): void {
    this.loading = true;
    this.errorMsg = '';
    this.blogService.getAllPosts()
      .pipe(finalize(() => (this.loading = false)))
      .subscribe({
        next: (data) => {
          this.posts = data || [];
        },
        error: (err) => {
          this.loading = false;
          // status 0 = CORS blocked
          if (err?.status !== 0) {
            this.errorMsg = err?.error?.message || 'Failed to load posts';
          }
        }
      });
  }

  retryLoadPosts(): void {
    this.blogService.getAllPosts().subscribe({
      next: (data) => {
        this.posts = data || [];
        this.errorMsg = '';
      },
      error: () => {}
    });
  }

  loadTrending(): void {
    this.blogService.getTrendingPosts(5).subscribe({
      next: (data) => (this.trendingPosts = data || []),
      error: () => {
        this.trendingPosts = [];
      }
    });
  }

  submitCreate(): void {
    this.submitted = true;
    if (!this.createModel.content.trim()) return;
    this.submitted = false;
    this.createPost();
  }

  submitComment(): void {
    this.commentSubmitted = true;
    if (!this.commentModel.content.trim()) return;
    this.commentSubmitted = false;
    this.addComment();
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
        this.createModel.imageUrl = imageData;
      })
      .catch(() => {
        this.errorMsg = 'Could not read selected image.';
      })
      .finally(() => {
        input.value = '';
      });
  }

  clearCreateImage(): void {
    this.createModel.imageUrl = null;
  }

  createPost(): void {
    if (!this.createModel.content.trim()) return;
    this.saving = true;
    const title = this.createModel.title.trim();
    const normalizedTitle = title ? title : null;

    const optimisticPost: PostSummary = {
      id: Date.now(),
      authorId: this.currentUserId,
      title: normalizedTitle,
      content: this.createModel.content.trim(),
      imageUrl: this.createModel.imageUrl,
      createdAt: new Date().toISOString(),
      updatedAt: new Date().toISOString(),
      commentsCount: 0,
      reactionsCount: 0
    };

    this.blogService
      .createPost({
        authorId: this.currentUserId,
        title: normalizedTitle,
        content: this.createModel.content.trim(),
        imageUrl: this.createModel.imageUrl
      })
      .pipe(finalize(() => (this.saving = false)))
      .subscribe({
        next: (created) => {
          this.closeCreateModal();
          const real: PostSummary = { ...created, commentsCount: 0, reactionsCount: 0 };
          this.posts = [real, ...this.posts];
          setTimeout(() => {
            this.loadPosts();
            this.loadTrending();
          }, 600);
        },
        error: (err) => {
          if (err?.status === 0 || err?.status === 201 || err?.status === 200) {
            this.closeCreateModal();
            this.posts = [optimisticPost, ...this.posts];
            setTimeout(() => {
              this.loadPosts();
              this.loadTrending();
            }, 1000);
          } else {
            this.errorMsg = err?.error?.message || 'Failed to create post';
          }
        }
      });
  }

  openPost(postId: number): void {
    this.loading = true;
    this.errorMsg = '';

    this.blogService
      .getPostById(postId)
      .pipe(finalize(() => (this.loading = false)))
      .subscribe({
        next: (post) => {
          this.selectedPost = post;
          this.modalDetails = true;
          const ownReaction = post.reactions.find((reaction) => reaction.userId === this.currentUserId)?.type;
          if (ownReaction) {
            this.userReactions = { ...this.userReactions, [postId]: ownReaction };
          }
        },
        error: (err) => {
          if (err?.status === 0) {
            const found = this.posts.find((p) => p.id === postId);
            if (found) {
              this.selectedPost = {
                id: found.id,
                authorId: found.authorId,
                title: found.title,
                content: found.content,
                imageUrl: found.imageUrl,
                createdAt: found.createdAt,
                updatedAt: found.updatedAt,
                comments: [],
                reactions: []
              };
              this.modalDetails = true;
            }
          } else {
            this.errorMsg = err?.error?.message || 'Failed to load post';
          }
        }
      });
  }

  addComment(): void {
    if (!this.selectedPost || !this.commentModel.content.trim()) return;

    const content = this.commentModel.content.trim();
    const optimistic: PostComment = {
      id: Date.now(),
      authorId: this.currentUserId,
      content,
      createdAt: new Date().toISOString(),
      updatedAt: new Date().toISOString(),
      postId: this.selectedPost.id
    };

    this.blogService
      .createComment({
        authorId: this.currentUserId,
        content,
        postId: this.selectedPost.id
      })
      .subscribe({
        next: (comment) => {
          this.commentModel.content = '';
          this.selectedPost = {
            ...this.selectedPost!,
            comments: [...(this.selectedPost!.comments || []), comment]
          };
          this.posts = this.posts.map((post) =>
            post.id === this.selectedPost!.id
              ? { ...post, commentsCount: post.commentsCount + 1 }
              : post
          );
        },
        error: (err) => {
          if (err?.status === 0 || err?.status === 201 || err?.status === 200) {
            this.commentModel.content = '';
            this.selectedPost = {
              ...this.selectedPost!,
              comments: [...(this.selectedPost!.comments || []), optimistic]
            };
            this.posts = this.posts.map((post) =>
              post.id === this.selectedPost!.id
                ? { ...post, commentsCount: post.commentsCount + 1 }
                : post
            );
          } else {
            this.errorMsg = err?.error?.message || 'Failed to add comment';
          }
        }
      });
  }

  onPostMouseEnter(postId: number): void {
    if (this.postHoverTimeout) {
      clearTimeout(this.postHoverTimeout);
    }
    this.hoveredPost = postId;
  }

  onPostMouseLeave(): void {
    this.postHoverTimeout = setTimeout(() => {
      this.hoveredPost = null;
    }, 200);
  }

  onCommentMouseEnter(commentId: number): void {
    if (this.commentHoverTimeout) {
      clearTimeout(this.commentHoverTimeout);
    }
    this.hoveredComment = commentId;
  }

  onCommentMouseLeave(): void {
    this.commentHoverTimeout = setTimeout(() => {
      this.hoveredComment = null;
    }, 200);
  }

  addCommentReaction(commentId: number, type: ReactionType): void {
    if (this.commentHoverTimeout) {
      clearTimeout(this.commentHoverTimeout);
    }

    const previousType = this.commentUserReactions[commentId];
    if (previousType === type) {
      this.hoveredComment = null;
      return;
    }

    const updated = { ...(this.commentReactions[commentId] || {}) };
    if (previousType && updated[previousType]) {
      updated[previousType] = Math.max(0, (updated[previousType] || 0) - 1);
      if (updated[previousType] === 0) {
        delete updated[previousType];
      }
    }

    updated[type] = (updated[type] || 0) + 1;
    this.commentUserReactions = { ...this.commentUserReactions, [commentId]: type };
    this.commentReactions = {
      ...this.commentReactions,
      [commentId]: updated
    };

    this.hoveredComment = null;
  }

  addReaction(postId: number, type: ReactionType): void {
    const localCurrent = this.userReactions[postId];
    if (localCurrent === type) {
      this.hoveredPost = null;
      return;
    }

    this.blogService.getReactionsByPost(postId).subscribe({
      next: (reactions) => {
        const serverCurrent = reactions.find((reaction) => reaction.userId === this.currentUserId)?.type;
        this.applyReactionChange(postId, type, serverCurrent || localCurrent);
      },
      error: () => {
        const detailsCurrent =
          this.selectedPost?.id === postId
            ? this.selectedPost.reactions.find((reaction) => reaction.userId === this.currentUserId)?.type
            : undefined;
        this.applyReactionChange(postId, type, detailsCurrent || localCurrent);
      }
    });
  }

  deletePost(postId: number): void {
    if (!confirm('Delete this post?')) return;

    this.blogService.deletePost(postId).subscribe({
      next: () => {
        this.posts = this.posts.filter((post) => post.id !== postId);
        this.loadTrending();
      },
      error: (err) => {
        if (err?.status === 0 || err?.status === 200 || err?.status === 204) {
          this.posts = this.posts.filter((post) => post.id !== postId);
          this.loadTrending();
        } else {
          this.errorMsg = err?.error?.message || 'Failed to delete post';
        }
      }
    });
  }

  closeDetails(): void {
    this.modalDetails = false;
    this.selectedPost = null;
    this.commentModel.content = '';
    this.commentSubmitted = false;
  }

  getReactionIcon(type?: string): string {
    if (!type) return this.reactionEmojis.LIKE;
    return this.reactionEmojis[type as ReactionType] || this.reactionEmojis.LIKE;
  }

  private resetCreateModel(): void {
    this.createModel.content = '';
    this.createModel.title = '';
    this.createModel.imageUrl = null;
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

  private applyReactionChange(postId: number, newType: ReactionType, previousType?: ReactionType): void {
    const hadPrevious = !!previousType;
    this.userReactions = { ...this.userReactions, [postId]: newType };
    this.applyLocalPostReaction(postId, newType, hadPrevious);
    this.hoveredPost = null;

    if (hadPrevious) {
      this.blogService.deleteReaction(postId, this.currentUserId).subscribe({
        next: () => this.syncAddReaction(postId, newType),
        error: () => this.syncAddReaction(postId, newType),
      });
      return;
    }

    this.syncAddReaction(postId, newType);
  }

  private syncAddReaction(postId: number, type: ReactionType): void {
    this.blogService.addReaction({ userId: this.currentUserId, postId, type }).subscribe({
      next: () => {},
      error: () => {},
    });
  }

  private applyLocalPostReaction(postId: number, type: ReactionType, hadPrevious: boolean): void {
    this.posts = this.posts.map((post) =>
      post.id === postId
        ? { ...post, reactionsCount: post.reactionsCount + (hadPrevious ? 0 : 1) }
        : post
    );

    if (this.selectedPost?.id !== postId) return;

    const reactions = [...(this.selectedPost.reactions || [])];
    const existingIndex = reactions.findIndex((reaction) => reaction.userId === this.currentUserId);
    if (existingIndex >= 0) {
      reactions[existingIndex] = { ...reactions[existingIndex], type };
    } else {
      const newReaction: Reaction = {
        id: Date.now(),
        userId: this.currentUserId,
        type,
        createdAt: new Date().toISOString(),
        postId
      };
      reactions.push(newReaction);
    }

    this.selectedPost = { ...this.selectedPost, reactions };
  }
}
