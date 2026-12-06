export interface Article {
    id: number;
    title: string;
    author: string;
    content: string;
    date: Date;
    theme: string;
    authorId?: number;
}